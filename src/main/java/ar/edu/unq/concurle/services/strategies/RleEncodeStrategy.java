package ar.edu.unq.concurle.services.strategies;

import ar.edu.unq.concurle.concurrency.interfaces.FutureTokens;
import ar.edu.unq.concurle.models.RleToken;
import ar.edu.unq.concurle.services.interfaces.RleStrategy;
import ar.edu.unq.concurle.tasks.EncodeTask;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedList;
import java.util.List;

public class RleEncodeStrategy implements RleStrategy<String, EncodeTask, List<RleToken>> {
    private final int amountWorkers;

    /**
     * Crea un RleEncodeStrategy con la cantidad de workers dados.
     *
     * @param amountWorkers cantidad de workers (Threads)
     */
    public RleEncodeStrategy(int amountWorkers) {
        this.amountWorkers = amountWorkers;
    }


    /**
     * Lee el contenido completo de un archivo de texto utilizando codificación UTF-8.
     *
     * @param filePath ruta del archivo a leer.
     * @return contenido completo del archivo como una cadena de texto.
     * 
     * @throws FileNotFoundException si el archivo no existe o la ruta corresponde a un directorio.
     * @throws IOException si ocurre un error durante la lectura del archivo.
     */
    @Override
    public String read(String filePath) throws IOException {
        File f = new File(filePath);

        if(!f.exists() || f.isDirectory()) { 
            throw new FileNotFoundException();
        }

        return Files.readString(Paths.get(filePath), StandardCharsets.UTF_8);
    }


    /**
     * Divide el texto de entrada en segmentos y crea las tareas de codificación que serán procesadas de forma concurrente.
     *
     * @param input texto que será dividido y procesado.
     * @return lista de tareas de codificación. Si el texto está vacío, se devuelve una lista vacía.
     */
    @Override
    public List<EncodeTask> createTasks(String input) {
        // Nota: El tamaño de cada segmento se calcula en función de la cantidad de workers configurados. 
        if (input == null || input.isEmpty()) return new LinkedList<>();

        int segmentSize = Math.max(1, input.length() / this.amountWorkers);

        List<EncodeTask> tasks = new LinkedList<>();
        int totalLength = input.length();
        FutureTokens lastLeft = null;

        for (int i = 0; i < totalLength; i += segmentSize) {
            /*Obs: Las tareas generadas se enlazan mediante FutureTokens para permitir la reconstrucción 
            ordenada del texto codificado.*/
            int end = Math.min(i + segmentSize, totalLength);
            String segment = input.substring(i, end);

            EncodeTask task = new EncodeTask(segment, lastLeft);
            tasks.add(task);

            lastLeft = task.getResult();
        }

        return tasks;
    }


    /**
     * Obtiene el resultado final de la codificación.
     *
     * @param tasks lista de tareas de codificación ejecutadas.
     * @return lista de tokens RLE resultante. Si la lista de tareas está vacía, se devuelve una lista vacía.
     */
    @Override
    public List<RleToken> extractResults(List<EncodeTask> tasks) {
        /*Obs: El texto reconstruido se recupera desde el FutureTokens asociado a la última tarea, el cual 
            contiene el resultado completo de la decodificación una vez que todas las tareas han finalizado.*/
        if (tasks.isEmpty()) {
            return List.of();
        }

        return tasks.getLast().getResult().await();
    }


    /**
     * Escribe la secuencia de tokens RLE en un archivo binario.
     * @param filePath ruta del archivo donde se almacenará el resultado de la codificación.
     * @param result lista de tokens RLE que se escribirán en el archivo.
     * @throws IOException si ocurre un error durante la creación o escritura del archivo de salida.
     */
    @Override
    public void write(String filePath, List<RleToken> result) throws IOException {
        /* Cada token es serializado utilizando su método write y enviado a un DataOutputStream.
        A los tokens se los encapsula en un BufferedOutputStream para mejorar el rendimiento de escritura*/
        DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(
                        Files.newOutputStream(Paths.get(filePath))
                )
        );

        for (RleToken token : result) token.write(out);
        out.close();
    }
}
