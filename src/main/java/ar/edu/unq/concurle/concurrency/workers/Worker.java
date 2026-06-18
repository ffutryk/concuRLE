package ar.edu.unq.concurle.concurrency.workers;

import ar.edu.unq.concurle.concurrency.WorkerCounter;
import ar.edu.unq.concurle.tasks.Task;
import ar.edu.unq.concurle.tasks.exceptions.PoisonPillException;
import ar.edu.unq.concurle.concurrency.Buffer;

/**
 * Hilo trabajador encargado de consumir y ejecutar tareas obtenidas desde un Buffer.
 * El worker permanece en ejecución consumiendo tareas de forma continua hasta recibir una tarea
 * que lance una PoisonPillException, utilizada como mecanismo de finalización.
 *
 * Al finalizar su ejecución, notifica al WorkerCounter que ha completado su trabajo.
 */
public class Worker extends Thread {
    Buffer buffer;
    WorkerCounter counter;
    

    /**
     * Crea un nuevo worker asociado a un buffer y un contador.
     *
     * @param buffer buffer desde el cual se obtendrán las tareas.
     * @param counter contador utilizado para registrar la finalización del worker.
     */
    public Worker(Buffer buffer, WorkerCounter counter) {
        this.buffer = buffer;
        this.counter = counter;
    }


    /**
     * Ejecuta el ciclo principal del worker.
     * El worker consume tareas del buffer y ejecuta su método Task.run(). Si una tarea lanza una
     * PoisonPillException, el ciclo se interrumpe y el worker finaliza su ejecución
     * Antes de terminar, informa al contador compartido que ha completado su trabajo.
     */
    @Override
    public void run() {
        while (true) {
            Task task = buffer.consumir();
            try {
                task.run();
            } catch (PoisonPillException e) {
                break;
            }
        }

        this.counter.done();
    }
}
