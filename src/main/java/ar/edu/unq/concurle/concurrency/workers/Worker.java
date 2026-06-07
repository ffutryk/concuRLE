package threadPool;

import buffer.Buffer;

public class Worker extends Thread {
    Buffer buffer;
    
    public Worker(Buffer buffer) {
        this.buffer = buffer;
    }

    @Override
    public void run() {
        while (true) {
            Runnable task = (Runnable) buffer.consumir();
            try {
                task.run();
            } catch (PoisonException e) {
                break;
            }
        }
    }
}
