package ar.edu.unq.concurle.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.ByteBuffer;
import java.util.LinkedList;

import org.junit.jupiter.api.Test;

import ar.edu.unq.concurle.concurrency.ThreadPool;
import ar.edu.unq.concurle.concurrency.WorkerCounter;
import ar.edu.unq.concurle.models.RleToken;
import ar.edu.unq.concurle.tasks.merges.DecodeMerge;
import ar.edu.unq.concurle.tasks.merges.EncodeMerge;

public class ConcurrencyTest {

    @Test
    void deberiaMergearLosResultadosDeLas2EncodeTaskHechasAnteriormente() {
        // Defino una tarea de codificación:
        EncodeTask leftTask = new EncodeTask("CBA");

        leftTask.run();

        // Defino una tarea de codificación:
        EncodeTask rightTask = new EncodeTask("AAABCC");

        rightTask.run();
        
        // Defino la tarea de Mergeo:
        EncodeMerge task = new EncodeMerge(
                leftTask.getResult(),
                rightTask.getResult()
        );

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('C', 1));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('A', 4));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('C', 2));

        assertEquals(esperado, task.getResult().await());
    }

    @Test
    void deberiaMergearLosResultadosDeLas2EncodeTaskHechasEnDistintoOrden() {
        // Defino una tarea de codificación:
        EncodeTask rightTask = new EncodeTask("AAABCC");

        rightTask.run();

        // Defino una tarea de codificación:
        EncodeTask leftTask = new EncodeTask("CBA");

        leftTask.run();

        // Defino la tarea de Mergeo:
        EncodeMerge task = new EncodeMerge(
                leftTask.getResult(),
                rightTask.getResult()
        );

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('C', 1));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('A', 4));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('C', 2));

        assertEquals(esperado, task.getResult().await());
    }

    @Test
    void deberiaMergearLosResultadosDeLas2Encode() {
        WorkerCounter counter = new WorkerCounter();
        ThreadPool    tPool   = new ThreadPool(3, 3, counter);

        // Defino una tarea de codificación:
        EncodeTask rightTask = new EncodeTask("AAABCC");

        // Defino una tarea de codificación:
        EncodeTask leftTask = new EncodeTask("CBA");

        // Defino la tarea de Mergeo:
        EncodeMerge task = new EncodeMerge(
                leftTask.getResult(),
                rightTask.getResult()
        );

        // Lanzo todas las tareas
        tPool.launch(rightTask);
        tPool.launch(leftTask);
        tPool.launch(task);

        // Lanzo PoisonPill
        tPool.stop();

        // Espero a que termine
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

        assertEquals(esperado, task.getResult().await());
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

        DecodeMerge task = new DecodeMerge(leftTask.getResult(), rightTask.getResult());

        tPool.launch(task);

        tPool.stop();

        try {
            counter.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        assertEquals("AABBBC", rightTask.getResult().await());
    }
}
