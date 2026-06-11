package ar.edu.unq.concurle.concurrency;

import java.util.concurrent.ConcurrentHashMap;

import ar.edu.unq.concurle.concurrency.workers.Worker;
import ar.edu.unq.concurle.tasks.PoisonPill;
import ar.edu.unq.concurle.tasks.Task;

public class ThreadPool {
    private Buffer buffer;
    private int workers;
    private WorkerCounter counter;
    private AdministradorLlaves admin;

    public ThreadPool(int N, int cantWorkers, WorkerCounter counter) {
        buffer = new Buffer(N);
        workers = cantWorkers;
        this.counter = counter;
        admin = new AdministradorLlaves(new ConcurrentHashMap<>(),counter);
        inicializeWorkers();
    }

    public void launch(Task task) {
        buffer.producir(task);
    }

    public void stop() {
        // Produzco N pildoras en el buffer que usan los workers para matar a N workers, en este caso N es la cantidad de workers que inicialice
        for (int i = 0; i < workers; i++) {
            buffer.producir(new PoisonPill());
        }
    }

    private void inicializeWorkers() {
        counter.add(workers);

        for(int i = 0; i < workers; i++) {
            Worker w = new Worker(buffer, counter);
            w.start();
        }
    }

    public AdministradorLlaves getAdmin(){
        return admin;
    }
}
