package ar.edu.unq.concurle.services;

import ar.edu.unq.concurle.concurrency.ThreadPool;
import ar.edu.unq.concurle.concurrency.WorkerCounter;
import ar.edu.unq.concurle.services.interfaces.RleStrategy;
import ar.edu.unq.concurle.services.strategies.BenchmarkStrategy;
import ar.edu.unq.concurle.services.strategies.RleDecodeStrategy;
import ar.edu.unq.concurle.services.strategies.RleEncodeStrategy;
import ar.edu.unq.concurle.tasks.Task;

import java.io.IOException;
import java.util.List;

public class RleService {
    private final int bufferSize;
    private final int amountWorkers;


    /**
     * Crea un RleService con la cantidad workers y el tamaño del buffer dados en parametro.
     *
     * @param amountWorkers cantidad de workers (threads).
     * @param bufferSize tamaño del buffer.
     */
    public RleService(int amountWorkers, int bufferSize) {
        this.bufferSize = bufferSize;
        this.amountWorkers = amountWorkers;
    }


    /**
     * Codifica un archivo de texto utilizando el algoritmo Run-Length Encoding (RLE)
     * y escribe el resultado en el archivo de salida especificado.
     *
     * @param inputFile ruta del archivo de entrada que será codificado.
     * @param outputFile ruta del archivo donde se almacenará el resultado de la codificación.
     * 
     * @return tiempo total de ejecución de la operación, expresado en nanosegundos.
     * 
     * @throws IOException si ocurre un error al leer el archivo de entrada o escribir el archivo de salida.
     * @throws InterruptedException si la ejecución es interrumpida mientras se procesa la codificación.
     */
    public long encode(String inputFile, String outputFile)
            throws IOException, InterruptedException {
        RleEncodeStrategy strategy = new RleEncodeStrategy(this.amountWorkers);
        return execute(strategy, inputFile, outputFile);
    }


    /**
     * Decodifica un archivo codificado mediante Run-Length Encoding (RLE)
     * y escribe el contenido reconstruido en el archivo de salida especificado.
     *
     * @param inputFile ruta del archivo de entrada que contiene los datos decodificados en formato RLE.
     * @param outputFile ruta del archivo donde se almacenará el resultado de la decodificación.
     * 
     * @return tiempo total de ejecución de la operación, expresado en nanosegundos.
     * 
     * @throws IOException si ocurre un error al leer el archivo de entrada o escribir el archivo de salida.
     * @throws InterruptedException si la ejecución es interrumpida mientras se procesa la decodificación.
     */
    public long decode(String inputFile, String outputFile)
            throws IOException, InterruptedException {
        RleDecodeStrategy strategy = new RleDecodeStrategy(this.amountWorkers);
        return execute(strategy, inputFile, outputFile);
    }

    public long record(String inputFile, String outputFile) 
            throws IOException, InterruptedException {
        BenchmarkStrategy strategy = new BenchmarkStrategy();
        return execute(strategy, inputFile, outputFile);
    }


    /**
     * Ejecuta una estrategia de procesamiento RLE sobre un archivo de entrada,
     * distribuyendo las tareas entre múltiples workers y almacenando el resultado
     * en el archivo de salida especificado.
     *
     * El flujo de ejecución consiste en:
     *   * Leer los datos de entrada.
     *   * Generar las tareas de procesamiento.
     *   * Ejecutar las tareas mediante un pool de workers.
     *   * Esperar la finalización de todos los workers.
     *   * Recolectar los resultados producidos por las tareas.
     *   * Escribir el resultado final en el archivo de salida.
     * 
     *
     * @param strategy estrategia que define cómo leer los datos, crear tareas, obtener los resultados y escribir la salida.
     * @param inputFile ruta del archivo de entrada.
     * @param outputFile ruta del archivo donde se escribirá el resultado.
     * @param <I> tipo de los datos de entrada procesados por la estrategia.
     * @param <T> tipo de tarea generada por la estrategia.
     * @param <R> tipo del resultado producido por la estrategia.
     * 
     * @return tiempo total de ejecución en nanosegundos.
     * 
     * @throws IOException si ocurre un error al leer el archivo de entrada o escribir el archivo de salida.
     * @throws InterruptedException si el hilo actual es interrumpido mientras espera la finalización de los workers.
     */
    private <I, T extends Task, R> long execute(RleStrategy<I, T, R> strategy, String inputFile, String outputFile)
            throws IOException, InterruptedException {
        I inputData = strategy.read(inputFile);
        
        WorkerCounter counter = new WorkerCounter();
        ThreadPool pool = new ThreadPool(bufferSize, amountWorkers, counter);

        long start = System.nanoTime();

        List<T> tasks = strategy.createTasks(inputData);

        for (T task : tasks) {
            pool.launch(task);
        }

        pool.stop();
        counter.await();

        R result = strategy.extractResults(tasks);
        strategy.write(outputFile, result);

        long elapsed = System.nanoTime() - start; //System.out.println("Tiempo: " + elapsed / 1_000_000.0 + "ms");
        return elapsed;
    }
}
