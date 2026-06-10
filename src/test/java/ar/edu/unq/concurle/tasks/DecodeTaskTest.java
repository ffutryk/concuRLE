package ar.edu.unq.concurle.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.ByteBuffer;

import org.junit.jupiter.api.Test;

public class DecodeTaskTest {

    @Test
    void deberiaDecodificarUnBufferVacio() {
        ByteBuffer bytes = ByteBuffer.allocate(0);

        DecodeTask task = new DecodeTask(bytes,null);

        task.run();

        assertEquals("", task.getResult().await());
    }

    @Test
    void deberiaDecodificarUnBufferDe8Bytes() {
        ByteBuffer bytes = ByteBuffer.allocate(8);
        bytes.putInt(65);
        bytes.putInt(1);
        bytes.flip();

        DecodeTask task = new DecodeTask(bytes,null);

        task.run();

        assertEquals("A", task.getResult().await());
    }

    @Test
    void deberiaCodificarUnaCadenaConCaracteresRepetidosConsecutivos() {
        ByteBuffer bytes = ByteBuffer.allocate(24);
        bytes.putInt(65);
        bytes.putInt(3);
        bytes.putInt(66);
        bytes.putInt(2);
        bytes.putInt(67);
        bytes.putInt(1);
        bytes.flip();

        DecodeTask task = new DecodeTask(bytes,null);

        task.run();

        assertEquals("AAABBC", task.getResult().await());
    }
}
