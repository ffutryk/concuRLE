package ar.edu.unq.concurle;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import com.opencsv.CSVWriter;

import ar.edu.unq.concurle.services.RleService;

/**
 * Ejecuta una serie de benchmarks sobre el servicio de compresión y descompresión RLE.
 * La ejecución realiza una etapa de calentamiento (warmup) para estabilizar el rendimiento de la JVM 
 * y posteriormente procesa todos los archivos ubicados dentro del directorio input, registrando los 
 * resultados en un archivo CSV.
 *
 * Para cada archivo se evalúan distintas configuraciones de cantidad de workers (1,4,8,16) y se 
 * almacena el tiempo de ejecución obtenido.
 */
public class BenchmarkRunner {

    /**
     * Punto de entrada de la aplicación. Inicializa el archivo CSV de salida, ejecuta los warmups,
     * procesa todos los archivos de entrada encontrados y elimina los archivos temporales generados 
     * durante la ejecución.
     *
     * @param args argumentos de línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        try {
            initializeCSV();

            // Warmups
            warmup();

            for (String path : getFilesFromRoot()) {
                String ext = path.substring(path.lastIndexOf('.') + 1); 

                executeTask(path, ext);
            }

            Files.deleteIfExists(Paths.get("temp.txt"));
            Files.deleteIfExists(Paths.get("temp.bin"));
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        } 
    }

    /**
     * Ejecuta los warmups correspondientes para equilibrar el output del benchmark
     *
     * @throws IOException si ocurre un error durante el recorrido.
     * @throws InterruptedException si algún hilo es interrumpido.
     */
    private static void warmup() throws IOException, InterruptedException {
        final int warmupPerSide = 50;

        for (int i = 0; i < warmupPerSide; i++) {
            task("encode", "input/large/low.txt", "temp.bin", 16, 128, true);
        }
        for (int i = 0; i < warmupPerSide; i++) {
            task("decode", "input/large/low.bin", "temp.txt", 16, 128, true);
        }
        for (int i = 0; i < warmupPerSide; i++) {
            task("encode", "input/large/high.txt", "temp.bin", 16, 128, true);
        }
        for (int i = 0; i < warmupPerSide; i++) {
            task("decode", "input/large/high.bin", "temp.txt", 16, 128, true);
        }
    }


    /**
     * Ejecuta el benchmark correspondiente a un archivo utilizando distintas cantidades de workers.
     *
     * @param path ruta del archivo a procesar.
     * @param ext extensión del archivo txt o bin.
     * @throws IOException si ocurre un error de entrada/salida.
     * @throws InterruptedException si algún hilo es interrumpido.
     */
    private static void executeTask(String path, String ext) throws IOException, InterruptedException {
        /*Obs: La cantidad de workers evaluada sigue la secuencia: 16, 8, 4 y 1. Como estoy dividiendo por 2,
        cuando tengo de resto 2 omito esa parte porque el enunciado no lo pide.*/
        for(int i = 16; i >= 1; i = i/2) {
            if (i == 2) {
                continue; // Por algun motivo no pide 2 workers
            }

            String tempExt = ext.equals("txt") ? ".bin" : ".txt";
            String mode    = ext.equals("txt") ? "encode" : "decode";

            //System.out.println(ext.equals("txt") + " " + tempExt + " " + mode + " "+ i);
            task(mode, path, "temp"+tempExt, i, 128, false);
        }
    }


    /**
     * Obtiene todos los archivos ubicados dentro del directorio input hasta una profundidad 
     * máxima de dos niveles.
     *
     * @return lista con las rutas de los archivos encontrados.
     * @throws IOException si ocurre un error durante el recorrido.
     */
    private static List<String> getFilesFromRoot() throws IOException {
        Path root = Paths.get("input");

        if (!Files.isDirectory(root)) {
            return List.of();
        }

        return Files.walk(root, 2)
                .filter(Files::isRegularFile)
                .map(Path::toString)
                .collect(Collectors.toList());
    }


    /**
     * Ejecuta una operación de compresión o descompresión y, opcionalmente, registra el resultado obtenido.
     *
     * @param mode modo de ejecución encode o decode.
     * @param input archivo de entrada.
     * @param output archivo de salida.
     * @param workers cantidad de workers utilizados.
     * @param bufferSize tamaño del buffer compartido.
     * @param isWarmup indica si la ejecución corresponde a una fase de calentamiento.
     * @throws IOException si ocurre un error de entrada/salida.
     * @throws InterruptedException si algún hilo es interrumpido.
     * @throws RuntimeException si el modo indicado no es válido.
     */
    private static void task(String mode, String input, String output, int workers, int bufferSize, boolean isWarmup) throws IOException, InterruptedException {
        RleService service = new RleService(workers, bufferSize);

        long timePassed = switch (mode.toLowerCase()) {
            case "encode" -> service.encode(input, output);
            case "decode" -> service.decode(input, output);
            default -> throw new RuntimeException("El modo ingresado no es valido");
        };

        if(!isWarmup) {
            writeOutput(mode, input, workers, timePassed); 
        }
    }


    /**
     * Registra el resultado de una ejecución en el archivo CSV de salida.
     * Cada fila contiene la ruta procesada, el modo de ejecución, el tiempo transcurrido en 
     * milisegundos y la cantidad de workers utilizados.
     *
     * @param mode modo ejecutado.
     * @param input archivo procesado.
     * @param workers cantidad de workers utilizados.
     * @param timePassed tiempo de ejecución en nanosegundos.
     * @throws IOException si ocurre un error al escribir el archivo.
     */
    private static void writeOutput(String mode, String input, int workers, long timePassed) throws IOException {
        // Lo hago asi para asegurarme que termine de escribir antes de pasar al siguiente
        // ya que cierro el writer al terminar este metodo.
        CSVWriter out = new CSVWriter(
            new FileWriter(
                new File("output.csv")
                , true
            )
        );
        out.writeNext(new String[]{input, mode, (timePassed / 1_000_000.0)+"", workers+""});
        out.close();
    }


    /**
     * Inicializa el archivo CSV utilizado para almacenar los resultados.
     * Si el archivo ya existe, agrega una marca indicando el inicio de una nueva ejecución. En caso contrario, 
     * crea el archivo y escribe la fila de encabezados.
     *
     * @throws IOException si ocurre un error al crear o modificar el archivo.
     */
    private static void initializeCSV() throws IOException {
        File file = new File("output.csv");

        if(file.exists()) {
            CSVWriter out = new CSVWriter(new FileWriter(file, true));
            String[] text = {"===== NEW EXECUTION =====","","",""};
            out.writeNext(text);
            out.close();
        } else {
            CSVWriter out = new CSVWriter(new FileWriter(file));
            String[] text = {"path","mode","elapsed_time","threads"};
            out.writeNext(text);
            out.close();
        }
    }
}
