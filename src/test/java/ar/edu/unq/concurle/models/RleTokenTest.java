package ar.edu.unq.concurle.models;

import ar.edu.unq.concurle.models.exceptions.DifferentCodepointOnMergeException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

import static org.junit.jupiter.api.Assertions.*;

class RleTokenTest {
    @Test
    void deberiaConvertirseAString() {
        RleToken token = new RleToken(65, 3);

        assertEquals("(65,3)", token.toString());
    }

    @Test
    void deberiaDecodificarElToken() {
        RleToken token = new RleToken('A', 4);

        assertEquals("AAAA", token.decode());
    }

    @Test
    void deberiaIndicarQuePuedeMergearseCuandoTienenElMismoCodePoint() {
        RleToken primero = new RleToken('A', 2);
        RleToken segundo = new RleToken('A', 5);

        assertTrue(primero.canMergeWith(segundo));
    }

    @Test
    void deberiaIndicarQueNoPuedeMergearseCuandoTienenDistintoCodePoint() {
        RleToken primero = new RleToken('A', 2);
        RleToken segundo = new RleToken('B', 5);

        assertFalse(primero.canMergeWith(segundo));
    }

    @Test
    void deberiaMergearDosTokensConElMismoCodePoint() {
        RleToken primero = new RleToken('A', 2);
        RleToken segundo = new RleToken('A', 5);

        RleToken fusionado = primero.mergeWith(segundo);

        assertEquals(new RleToken('A', 7), fusionado);
    }

    @Test
    void deberiaLanzarUnaExcepcionAlIntentarMergearTokensConDistintoCodePoint() {
        RleToken primero = new RleToken('A', 2);
        RleToken segundo = new RleToken('B', 5);

        assertThrows(
                DifferentCodepointOnMergeException.class,
                () -> primero.mergeWith(segundo)
        );
    }

    @Test
    void deberiaDecodificarCorrectamenteUnCodePointUnicode() {
        RleToken token = new RleToken(128512, 3);

        assertEquals("😀😀😀", token.decode());
    }

    @Test
    void deberiaSerializarCodePointYCantidadAlEscribirse() throws IOException {
        RleToken token = new RleToken(65, 3);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);

        token.write(out);

        ByteBuffer buffer = ByteBuffer.wrap(bytes.toByteArray());

        assertEquals(65, buffer.getInt());
        assertEquals(3, buffer.getInt());
    }

    @Test
    void deberiaDeserializarUnTokenDesdeUnByteBuffer() {
        ByteBuffer buffer = ByteBuffer.allocate(8);

        buffer.putInt(65);
        buffer.putInt(3);
        buffer.flip();

        RleToken token = RleToken.read(buffer);

        assertEquals(new RleToken(65, 3), token);
    }

    @Test
    void deberiaRecuperarElMismoTokenLuegoDeEscribirloYLeerlo() throws IOException {
        RleToken original = new RleToken(65, 3);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);

        original.write(out);

        ByteBuffer buffer = ByteBuffer.wrap(bytes.toByteArray());

        RleToken recuperado = RleToken.read(buffer);

        assertEquals(original, recuperado);
    }
}