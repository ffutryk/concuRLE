package ar.edu.unq.concurle.concurrency.workers;

import ar.edu.unq.concurle.concurrency.WorkerCounter;
import ar.edu.unq.concurle.tasks.Task;
import ar.edu.unq.concurle.tasks.exceptions.PoisonPillException;
import ar.edu.unq.concurle.concurrency.Buffer;

public class Worker extends Thread {
    Buffer buffer;
    WorkerCounter counter;
    
    public Worker(Buffer buffer, WorkerCounter counter) {
        this.buffer = buffer;
        this.counter = counter;
    }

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
