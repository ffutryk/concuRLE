package ar.edu.unq.concurle.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ar.edu.unq.concurle.concurrency.PromiseTokens;
import ar.edu.unq.concurle.concurrency.ThreadPool;
import ar.edu.unq.concurle.concurrency.WorkerCounter;
import ar.edu.unq.concurle.models.RleToken;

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
        MergeTask task = new MergeTask(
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
        MergeTask task = new MergeTask(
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
        MergeTask task = new MergeTask(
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
}
