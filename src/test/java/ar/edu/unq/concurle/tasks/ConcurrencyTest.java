package ar.edu.unq.concurle.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.ByteBuffer;
import java.util.LinkedList;

import ar.edu.unq.concurle.concurrency.RleTokenBuffer;
import org.junit.jupiter.api.Test;

import ar.edu.unq.concurle.concurrency.ThreadPool;
import ar.edu.unq.concurle.concurrency.WorkerCounter;
import ar.edu.unq.concurle.models.RleToken;

public class ConcurrencyTest {

    @Test
    void deberiaMergearLosResultadosDeLas2EncodeTaskHechasAnteriormente() {
        RleTokenBuffer shared = new RleTokenBuffer();
        EncodeTask leftTask = new EncodeTask("CBA", null, shared);

        leftTask.run();

        // Defino una tarea de codificación:
        EncodeTask rightTask = new EncodeTask("AAABCC", shared, null);

        rightTask.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('C', 1));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('A', 4));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('C', 2));

        LinkedList<RleToken> resultado = leftTask.getResults();
        resultado.addAll(rightTask.getResults());

        assertEquals(esperado, resultado);
    }

    @Test
    void deberiaMergearLosResultadosDeLas2EncodeTaskHechasEnDistintoOrden() throws InterruptedException {
        RleTokenBuffer shared = new RleTokenBuffer();
        EncodeTask leftTask = new EncodeTask("CBA", null, shared);
        EncodeTask rightTask = new EncodeTask("AAABCC", shared, null);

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

        LinkedList<RleToken> resultado = leftTask.getResults();
        resultado.addAll(rightTask.getResults());

        assertEquals(esperado, resultado);
    }

    @Test
    void deberiaMergearLosResultadosDeLas2Encode() {
        WorkerCounter counter = new WorkerCounter();
        ThreadPool    tPool   = new ThreadPool(3, 3, counter);

        // Defino una tarea de codificación:
        RleTokenBuffer shared = new RleTokenBuffer();
        EncodeTask leftTask = new EncodeTask("CBA", null, shared);
        EncodeTask rightTask = new EncodeTask("AAABCC", shared, null);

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

        LinkedList<RleToken> resultado = leftTask.getResults();
        resultado.addAll(rightTask.getResults());

        assertEquals(esperado, resultado);
    }

    @Test
    void deberiaMergearLosResultadosDeLas2Decode() {
        WorkerCounter counter = new WorkerCounter();
        ThreadPool    tPool   = new ThreadPool(3, 3, counter);

        ByteBuffer bytes1 = ByteBuffer.allocate(16);
        bytes1.putInt(65);
        bytes1.putInt(2);
        bytes1.putInt(66);
        bytes1.putInt(1);
        bytes1.flip();

        ByteBuffer bytes2 = ByteBuffer.allocate(16);
        bytes2.putInt(66);
        bytes2.putInt(2);
        bytes2.putInt(67);
        bytes2.putInt(1);
        bytes2.flip();

        // Defino una tarea de codificación:
        DecodeTask leftTask = new DecodeTask(bytes1, null);
        DecodeTask rightTask = new DecodeTask(bytes2, leftTask.getResult());

        tPool.launch(rightTask);
        tPool.launch(leftTask);

        tPool.stop();

        try {
            counter.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        assertEquals("AABBBC", rightTask.getResult().await());
    }
}
