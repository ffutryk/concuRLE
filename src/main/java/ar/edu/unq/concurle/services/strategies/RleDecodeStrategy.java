package ar.edu.unq.concurle.services.strategies;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedList;
import java.util.List;

import ar.edu.unq.concurle.concurrency.interfaces.FutureString;
import ar.edu.unq.concurle.services.interfaces.RleStrategy;
import ar.edu.unq.concurle.tasks.DecodeTask;

public class RleDecodeStrategy implements RleStrategy<byte[], DecodeTask, String> {
    private final int amountWorkers;


    /**
     * Crea un RleDecodeStrategy con la cantidad de workers dados.
     *
     * @param amountWorkers cantidad de workers (threads).
     */
    public RleDecodeStrategy(int amountWorkers) {
        this.amountWorkers = amountWorkers;
    }


    /**
     * Lee el contenido completo de un archivo y lo devuelve como un arreglo de bytes.
     * @param filePath ruta del archivo a leer.
     * 
     * @return arreglo de bytes que contiene el contenido completo del archivo.
     * 
     * @throws FileNotFoundException si el archivo no existe o la ruta corresponde a un directorio.
     * @throws IOException si ocurre un error durante la lectura del archivo.
     */
    @Override
    public byte[] read(String filePath) throws IOException {
        File f = new File(filePath);

        if(!f.exists() || f.isDirectory()) { 
            throw new FileNotFoundException();
        }
        return Files.readAllBytes(Paths.get(filePath)); //con Paths.get(...) convierte la ruta en un path 
    }


    /**
     * Divide los datos codificados en formato RLE en múltiples tareas de decodificación para 
     * su procesamiento concurrente.
     *
     * La entrada se interpreta como una secuencia de bloques de 8 bytes, donde cada bloque 
     * representa un token RLE compuesto por:
     *   * 4 bytes correspondientes al carácter codificado.
     *   * 4 bytes correspondientes a la cantidad de repeticiones del carácter.
     *
     * @param inputData datos codificados en formato RLE.
     * @return lista de tareas de decodificación. Si la entrada está vacía, se devuelve una lista vacía.
     */
    @Override
    public List<DecodeTask> createTasks(byte[] inputData) {
        /*Nota: Los bloques se distribuyen de la forma más uniforme posible entre los workers configurados. 
            Si la cantidad de bloques no es divisible exactamente por la cantidad de workers, los bloques 
            restantes se asignan a los primeros workers.*/
       if (inputData == null || inputData.length == 0) return new LinkedList<>();
        int cantBloques = inputData.length / 8;   
        int cantParaWorkers = cantBloques / amountWorkers;
        int resto = cantBloques % amountWorkers;
        
        ByteBuffer buffer = ByteBuffer.wrap(inputData);
        List<DecodeTask> tasks = new LinkedList<>();
        FutureString lastLeft = null;

        for (int w = 0; w < amountWorkers; w++) {
            /*Obs: Las tareas generadas se enlazan mediante FutureString para permitir la reconstrucción 
            ordenada del texto decodificado.*/
            int bloquesWorker = cantParaWorkers + (w < resto ? 1 : 0);
            ByteBuffer combined = ByteBuffer.allocate(bloquesWorker * 8);

            for (int b = 0; b < bloquesWorker; b++) {
                combined.putInt(buffer.getInt());         //putInt toma de 4 bytes, por eso hago 2
                combined.putInt(buffer.getInt());
            }
            /*Nota: flip() sirve para colocar la posicion devuelta en 0. Sin esto la posicion es el limite del 
            bytebuffer que se fue moviendo a medida que lo escribi con putInt()*/
            combined.flip(); 
            DecodeTask task = new DecodeTask(combined, lastLeft);
            tasks.add(task);

            lastLeft = task.getResult();
        }

        return tasks;
    }


    /**
     * Obtiene el resultado final de la decodificación a partir de las tareas ejecutadas.
 
     * @param tasks lista de tareas de decodificación.
     * @return cadena de texto resultante de la decodificación. Si la lista de tareas está vacía, se devuelve 
     * una cadena vacía.
     */
    @Override
    public String extractResults(List<DecodeTask> tasks) {
        /*Obs: El texto reconstruido se recupera desde el FutureString asociado a la última tarea, el cual 
            contiene el resultado completo de la decodificación una vez que todas las tareas han finalizado.*/
        if (tasks.isEmpty()) {
            return "";
        }

        return tasks.getLast().getResult().await();
    }


    /**
     * Escribe el texto decodificado en un archivo utilizando codificación UTF-8.
     *
     * @param filePath ruta del archivo donde se almacenará el texto resultante.
     * @param result texto que se escribirá en el archivo.
     * @throws IOException si ocurre un error durante la creación o escritura del archivo.
     */
    @Override
    public void write(String filePath, String result) throws IOException {
        /*Nota: Si el archivo especificado ya existe, su contenido será sobrescrito.Si no existe, 
        se creará automáticamente.*/
        Files.writeString(Paths.get(filePath), result, StandardCharsets.UTF_8);
    }
    
}
