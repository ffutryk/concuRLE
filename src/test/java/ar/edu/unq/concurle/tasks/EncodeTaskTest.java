package ar.edu.unq.concurle.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedList;

import ar.edu.unq.concurle.concurrency.RleTokenBuffer;
import org.junit.jupiter.api.Test;

import ar.edu.unq.concurle.models.RleToken;

class EncodeTaskTest {

    @Test
    void deberiaCodificarUnaCadenaVacia() {
        EncodeTask task = new EncodeTask("", null, null);

        task.run();

        assertTrue(task.getResults().isEmpty());
    }

    @Test
    void deberiaCodificarUnaCadenaSinRepeticiones() {
        EncodeTask task = new EncodeTask("ABC", null, null);

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('A', 1));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('C', 1));

        assertEquals(esperado, task.getResults());
    }

    @Test
    void deberiaCodificarUnaCadenaConCaracteresRepetidosConsecutivos() {
        EncodeTask task = new EncodeTask("AAABCC", null, null);

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('A', 3));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('C', 2));

        assertEquals(esperado, task.getResults());
    }

    @Test
    void deberiaMergearElTokenRecibidoDesdeLaIzquierda() {
        RleTokenBuffer leftBorder = new RleTokenBuffer();

        leftBorder.producir(new RleToken('A', 2));

        EncodeTask task = new EncodeTask(
                "AAA",
                leftBorder,
                null
        );

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('A', 5));

        assertEquals(esperado, task.getResults());
    }

    @Test
    void deberiaAgregarElTokenDeLaIzquierdaSiNoPuedeMergearlo() {
        RleTokenBuffer leftBorder = new RleTokenBuffer();

        leftBorder.producir(new RleToken('B', 2));

        EncodeTask task = new EncodeTask(
                "AAA",
                leftBorder,
                null
        );

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('B', 2));
        esperado.add(new RleToken('A', 3));

        assertEquals(esperado, task.getResults());
    }

    @Test
    void deberiaPublicarElUltimoTokenEnElBufferDerecho() throws InterruptedException {
        RleTokenBuffer rightBorder = new RleTokenBuffer();

        EncodeTask task = new EncodeTask(
                "AAABB",
                null,
                rightBorder
        );

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('A', 3));

        assertEquals(esperado, task.getResults());

        assertEquals(
                new RleToken('B', 2),
                rightBorder.consumir()
        );
    }

    @Test
    void deberiaMergearElTokenDeLaIzquierdaYPublicarALaDerecha() throws InterruptedException {
        RleTokenBuffer leftBorder = new RleTokenBuffer();
        RleTokenBuffer rightBorder = new RleTokenBuffer();

        leftBorder.producir(new RleToken('A', 2));

        EncodeTask task = new EncodeTask(
                "AAABB",
                leftBorder,
                rightBorder
        );

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('A', 5));

        assertEquals(esperado, task.getResults());

        assertEquals(
                new RleToken('B', 2),
                rightBorder.consumir()
        );
    }
}