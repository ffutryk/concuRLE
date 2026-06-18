package ar.edu.unq.concurle.concurrency;

import ar.edu.unq.concurle.concurrency.workers.Worker;
import ar.edu.unq.concurle.tasks.PoisonPill;
import ar.edu.unq.concurle.tasks.Task;


/**
 * Implementa un pool de hilos basado en el patrón productor-consumidor.
 *
 * Las tareas enviadas mediante launch(Task) son almacenadasen un buffer compartido y procesadas
 * de forma concurrente por un conjunto fijo de workers.
 *
 * La finalización de los workers se realiza mediante el envío de instancias de PoisonPill, 
 * una por cada worker activo.
 */
public class ThreadPool {
    private Buffer buffer;
    private int workers;
    private WorkerCounter counter;  //Contador utilizado para registrar workers activos.


    /**
     * Crea un nuevo pool de hilos e inicializa los workers.
     *
     * @param N capacidad máxima del buffer compartido.
     * @param cantWorkers cantidad de workers que procesarán tareas.
     * @param counter contador de workers activos.
     */
    public ThreadPool(int N, int cantWorkers, WorkerCounter counter) {
        buffer = new Buffer(N);
        workers = cantWorkers;
        this.counter = counter;
        inicializeWorkers();
    }


    /**
     * Envía una tarea para que sea ejecutada por algún worker del pool.
     *
     * @param task tarea a ejecutar.
     */
    public void launch(Task task) {
        /*Obs: La tarea se agrega al buffer compartido y será procesada cuando un worker se encuentre disponible */
        buffer.producir(task);
    }


    /**
     * Solicita la detención de todos los workers del pool. Para ello, inserta una  PoisonPill por cada worker
     * activo en el buffer. Cuando un worker consume una de estas tareas especiales, finaliza su ejecución.
     */
    public void stop() {
        for (int i = 0; i < workers; i++) {
            buffer.producir(new PoisonPill());
        }
    }


    /**
     * Inicializa y pone en ejecución todos los workers del pool.
     * Antes de crearlos, registra la cantidad total de workers en el contador compartido.
     */
    private void inicializeWorkers() {
        counter.add(workers);

        for(int i = 0; i < workers; i++) {
            Worker w = new Worker(buffer, counter);
            w.start();
        }
    }
}
