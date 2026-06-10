package ar.edu.unq.concurle.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedList;

import org.junit.jupiter.api.Test;

import ar.edu.unq.concurle.concurrency.ThreadPool;
import ar.edu.unq.concurle.concurrency.WorkerCounter;
import ar.edu.unq.concurle.models.RleToken;

public class ConcurrencyTest {

    @Test
    void deberiaMergearLosResultadosDeLas2EncodeTaskHechasAnteriormente() {
        // Defino una tarea de codificación:
        EncodeTask leftTask = new EncodeTask("CBA", null);

        leftTask.run();

        // Defino una tarea de codificación:
        EncodeTask rightTask = new EncodeTask("AAABCC", leftTask.getResult());

        rightTask.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('C', 1));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('A', 4));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('C', 2));

        assertEquals(esperado, rightTask.getResult().await());
    }

    @Test
    void deberiaMergearLosResultadosDeLas2EncodeTaskHechasEnDistintoOrden() throws InterruptedException {
        EncodeTask leftTask = new EncodeTask("CBA", null);
        EncodeTask rightTask = new EncodeTask("AAABCC", leftTask.getResult());

        // Las ejecuto en threads porque si no el await bloquea el test
        Thread rightThread = new Thread(rightTask::run);
        Thread leftThread = new Thread(leftTask::run);

        rightThread.start();
        leftThread.start();

        rightThread.join();
        leftThread.join();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('C', 1));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('A', 4));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('C', 2));

        assertEquals(esperado, rightTask.getResult().await());
    }

    @Test
    void deberiaMergearLosResultadosDeLas2Encode() {
        WorkerCounter counter = new WorkerCounter();
        ThreadPool    tPool   = new ThreadPool(3, 3, counter);

        // Defino una tarea de codificación:
        EncodeTask leftTask = new EncodeTask("CBA", null);
        EncodeTask rightTask = new EncodeTask("AAABCC", leftTask.getResult());

        tPool.launch(rightTask);
        tPool.launch(leftTask);

        tPool.stop();

        try {
            counter.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('C', 1));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('A', 4));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('C', 2));

        assertEquals(esperado, rightTask.getResult().await());
    }
}
