package ar.edu.unq.concurle.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedList;

import org.junit.jupiter.api.Test;

import ar.edu.unq.concurle.models.RleToken;

class EncodeTaskTest {

    @Test
    void deberiaCodificarUnaCadenaVacia() {
        EncodeTask task = new EncodeTask("", null);

        task.run();

        assertTrue(task.getResult().await().isEmpty());
    }

    @Test
    void deberiaCodificarUnaCadenaSinRepeticiones() {
        EncodeTask task = new EncodeTask("ABC", null);

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('A', 1));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('C', 1));

        assertEquals(esperado, task.getResult().await());
    }

    @Test
    void deberiaCodificarUnaCadenaConCaracteresRepetidosConsecutivos() {
        EncodeTask task = new EncodeTask("AAABCC", null);

        task.run();

        LinkedList<RleToken> esperado = new LinkedList<>();
        esperado.add(new RleToken('A', 3));
        esperado.add(new RleToken('B', 1));
        esperado.add(new RleToken('C', 2));

        assertEquals(esperado, task.getResult().await());
    }
}