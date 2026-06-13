package ar.edu.unq.concurle.tasks;

import java.nio.ByteBuffer;

import ar.edu.unq.concurle.models.RleToken;
import lombok.Getter;

public class DecodeTask extends Task {
    @Getter
    private final ByteBuffer segment;

    @Getter
    String results;

    /**
     * Crea una tarea encargada en decodificar un segmento de bytes
     * y convertirlo en una cadena de texto.
     *
     * @param segment contenedor con los bytes a decodificar
    */
    public DecodeTask(ByteBuffer segment) {
        this.segment = segment;
    }

    /**
     * Decodifica el segmento asignado
     */
    @Override
    public void run() {
        this.results = decode(this.segment);
    }

    /**
     * Decodifica los tokens RLE contenidos en el segmento recibido
     * y reconstruye la cadena de texto original.
     *
     * @param segment buffer que contiene los tokens codificados
     * @return cadena resultante de la decodificación
     */
    private String decode(ByteBuffer segment) {
        StringBuilder builder = new StringBuilder();

        while (segment.remaining() >= 8) {
            RleToken token = RleToken.read(segment);
            builder.append(token.decode());
        }

        return builder.toString();
    }
}
