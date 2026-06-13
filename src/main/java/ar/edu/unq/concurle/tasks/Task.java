package ar.edu.unq.concurle.tasks;

/**
 * Representa una task ejecutable por los workers. 
 * Las subclases deben definir la lógica/implementacion de la task.
 */
public abstract class Task implements Runnable {
    public Task() {}

    /**
     * Ejecuta la lógica asociada a la tarea.
     */
    @Override
    public abstract void run();
}
