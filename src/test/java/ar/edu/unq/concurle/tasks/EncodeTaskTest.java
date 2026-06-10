package ar.edu.unq.concurle.tasks;

import ar.edu.unq.concurle.concurrency.RleBuffer;
import ar.edu.unq.concurle.models.RleToken;
import org.junit.jupiter.api.Test;

import java.util.LinkedList;

import static org.junit.jupiter.api.Assertions.*;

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
        RleBuffer leftBorder = new RleBuffer();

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
    void deberiaAgregarElTokenDeLaIzquierdaSiNoPuedeFusionarlo() {
        RleBuffer leftBorder = new RleBuffer();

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
        RleBuffer rightBorder = new RleBuffer();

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
    void deberiaFusionarConLaIzquierdaYPublicarALaDerecha() throws InterruptedException {
        RleBuffer leftBorder = new RleBuffer();
        RleBuffer rightBorder = new RleBuffer();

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