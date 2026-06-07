package ar.edu.unq.concurle.tasks;

public abstract class Task implements Runnable {
    public Task() {}

    @Override
    public abstract void run();
}
