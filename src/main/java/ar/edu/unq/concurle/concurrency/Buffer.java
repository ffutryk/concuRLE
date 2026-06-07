package ar.edu.unq.concurle.concurrency;

import ar.edu.unq.concurle.tasks.Task;

public class Buffer {
    private Task[] buffer;

    public Buffer (int size) {
        this.buffer = new Task[size];
    }
}
