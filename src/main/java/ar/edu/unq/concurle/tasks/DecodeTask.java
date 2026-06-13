package ar.edu.unq.concurle.tasks;

import java.nio.ByteBuffer;

import ar.edu.unq.concurle.concurrency.PromiseString;
import ar.edu.unq.concurle.concurrency.interfaces.FutureString;
import ar.edu.unq.concurle.models.RleToken;

public class DecodeTask extends Task {
    private final ByteBuffer    segment;
    private final FutureString  leftResult;
    private final PromiseString result = new PromiseString();

    /**
     * Crea una tarea encargada en decodificar un segmento de bytes
     * y convertirlo en una cadena de texto.
     *
     * @param segment contenedor con los bytes a decodificar
     * @param leftResult resultado futuro de la decodificación anterior
    */
    public DecodeTask(ByteBuffer segment, FutureString leftResult) {
        this.segment = segment;
        this.leftResult = leftResult;
    }



    /**
     * Decodifica el segmento asignado y, si existe un resultado previo,
     * espera su finalización para concatenarlo con la decodificación actual.
     * Finalmente almacena el resultado combinado en la promesa asociada.
     */
    @Override
    public void run() {
        String myTokens = decode(this.segment);

        if (this.leftResult != null) {
            String leftString = leftResult.await();
            myTokens = leftString.concat(myTokens);
        }

        this.result.set(myTokens);
    }

    /**
     * Devuelve el resultado futuro asociado a esta tarea.
     * @return FutureString que contendrá la cadena resultante de la decodificación.
     */
    public FutureString getResult() {
        return this.result;
    }


    /**
     * Decodifica los tokens RLE contenidos en el segmento recibido
     * y reconstruye la cadena de texto original.
     *
     * @param segment buffer que contiene los tokens codificados
     * @return cadena resultante de la decodificación
     */
    private String decode(ByteBuffer segment) {
        String tokens = new String();

        while (segment.remaining() >= 8) {
            RleToken token = RleToken.read(segment);
            tokens = tokens.concat(token.decode());
        }

        return tokens;
    }
}
