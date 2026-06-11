package ar.edu.unq.concurle.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedList;

import org.junit.jupiter.api.Test;

import ar.edu.unq.concurle.concurrency.PromiseTokens;
import ar.edu.unq.concurle.models.RleToken;
import ar.edu.unq.concurle.tasks.merges.EncodeMerge;
import ar.edu.unq.concurle.tasks.merges.MergeTask;

class EncodeMergeTest {

    @Test
    void deberiaMergearLosResultadosYFusionarlos() {
        LinkedList<RleToken> leftResult  = new LinkedList<RleToken>();
        LinkedList<RleToken> rightResult = new LinkedList<RleToken>();

        PromiseTokens leftPromise  = new PromiseTokens();
        PromiseTokens rightPromise = new PromiseTokens();

        leftResult.add(new RleToken('A', 2));
        rightResult.add(new RleToken('A', 2));

        leftPromise.set(leftResult);
        rightPromise.set(rightResult);

        EncodeMerge task = new EncodeMerge(
                leftPromise,
                rightPromise
        );

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('A', 4));

        assertEquals(esperado, task.getResult().await());
    }

    @Test
    void deberiaMergearlosResultadosSinFusionarlos() {
        LinkedList<RleToken> leftResult  = new LinkedList<RleToken>();
        LinkedList<RleToken> rightResult = new LinkedList<RleToken>();

        PromiseTokens leftPromise  = new PromiseTokens();
        PromiseTokens rightPromise = new PromiseTokens();

        leftResult.add(new RleToken('A', 2));
        rightResult.add(new RleToken('B', 2));

        leftPromise.set(leftResult);
        rightPromise.set(rightResult);

        EncodeMerge task = new EncodeMerge(
                leftPromise,
                rightPromise
        );

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();

        esperado.add(new RleToken('A', 2));
        esperado.add(new RleToken('B', 2));

        assertEquals(esperado, task.getResult().await());
    }

    @Test
    void deberiaMergearLosResultadosYFusionarSoloLasPuntas() {
        LinkedList<RleToken> leftResult  = new LinkedList<RleToken>();
        LinkedList<RleToken> rightResult = new LinkedList<RleToken>();

        PromiseTokens leftPromise  = new PromiseTokens();
        PromiseTokens rightPromise = new PromiseTokens();

        leftResult.add(new RleToken('A', 2));
        leftResult.add(new RleToken('B', 2));

        rightResult.add(new RleToken('B', 2));
        rightResult.add(new RleToken('A', 2));

        leftPromise.set(leftResult);
        rightPromise.set(rightResult);

        EncodeMerge task = new EncodeMerge(
                leftPromise,
                rightPromise
        );

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('A', 2));
        esperado.add(new RleToken('B', 4));
        esperado.add(new RleToken('A', 2));

        assertEquals(esperado, task.getResult().await());
    }

    @Test
    void deberiaMergearLosResultadosYNoFusionarlos() {
        LinkedList<RleToken> leftResult  = new LinkedList<RleToken>();
        LinkedList<RleToken> rightResult = new LinkedList<RleToken>();

        PromiseTokens leftPromise  = new PromiseTokens();
        PromiseTokens rightPromise = new PromiseTokens();

        leftResult.add(new RleToken('A', 2));
        leftResult.add(new RleToken('B', 2));

        rightResult.add(new RleToken('C', 2));
        rightResult.add(new RleToken('D', 2));

        leftPromise.set(leftResult);
        rightPromise.set(rightResult);

        EncodeMerge task = new EncodeMerge(
                leftPromise,
                rightPromise
        );

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('A', 2));
        esperado.add(new RleToken('B', 2));
        esperado.add(new RleToken('C', 2));
        esperado.add(new RleToken('D', 2));

        assertEquals(esperado, task.getResult().await());
    }
}