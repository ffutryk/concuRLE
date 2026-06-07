package threadPool;

import buffer.Buffer;

public class ThreadPool {
    private Buffer buffer;
    private int workers;

    public ThreadPool(int N, int cantWorkers) {
        buffer = new Buffer(N);
        workers = cantWorkers;
        inicializeWorkers();
    }

    public void launch(Runnable task) {
        buffer.producir(task);
    }

    public void stop() {
        // Produzco N pildoras en el buffer que usan los workers para matar a N workers, en este caso N es la cantidad de workers que inicialice
        for (int i = 0; i < workers; i++) {
            buffer.producir(new PoisonPill());
        }
    }

    private void inicializeWorkers() {
        for(int i = 0; i < workers; i++) {
            Worker w = new Worker(buffer);
            w.start();
        }
    }
}
