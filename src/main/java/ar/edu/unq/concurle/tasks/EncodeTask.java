package ar.edu.unq.concurle.tasks;

import java.util.LinkedList;

import ar.edu.unq.concurle.concurrency.RleTokenBuffer;
import ar.edu.unq.concurle.models.RleToken;
import lombok.Getter;

public class EncodeTask extends Task {
    private final RleTokenBuffer leftBorder;
    private final RleTokenBuffer rightBorder;

    @Getter
    private final String segment;

    @Getter
    LinkedList<RleToken> results;

    /**
     * Crea una tarea encargada en codificar un segmento de texto
     * utilizando el algoritmo RLE.
     *
     * @param segment segmento de texto a codificar
     * @param leftBorder {@link RleTokenBuffer} compartido con la task que se encarga de codificar el segmento a la izquierda
     * @param rightBorder {@link RleTokenBuffer} compartido con la task que se encarga de codificar el segmento a la derecha
     */
    public EncodeTask(String segment, RleTokenBuffer leftBorder, RleTokenBuffer rightBorder) {
        this.segment = segment;
        this.leftBorder = leftBorder;
        this.rightBorder = rightBorder;
    }

    /**
     * Codifica el segmento de texto asignado utilizando RLE.
     * Si existe un segmento a la izquierda, obtiene el token
     * compartido a través del buffer y lo fusiona con el primer
     * token local cuando corresponde.
     * Si existe un segmento a la derecha, publica el último token
     * local para permitir un merge.
     */
    @Override
    public void run() {
        try {
            LinkedList<RleToken> tokens = encode(this.segment);

            if(this.leftBorder != null) mergeLeft(tokens);
            if(this.rightBorder != null) publishLastToRight(tokens);

            this.results = tokens;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Algo malió sal", e);
        }
    }

    /**
     * Codifica el string recibido utilizando el algoritmo RLE.
     * Recorre cada punto de código Unicode y genera los tokens correspondientes.
     *
     * @param segment texto a codificar
     * @return lista de tokens generados a partir del segmento
     */
    private LinkedList<RleToken> encode(String segment) {
        LinkedList<RleToken> tokens = new LinkedList<RleToken>();

        segment.codePoints().forEach(cp -> processSegmentCodepoint(cp, tokens));

        return tokens;
    }

    /** 
     * Dado un codePoint y una lista de tokens RLE, procesa el codePoint y actualiza la lista.
     * Si codePoint coincide con el del último token de la lista, incrementa su contador.
     * En caso contrario, agrega un nuevo token.
     *
     * @param codePoint punto de código Unicode a procesar
     * @param tokens lista de tokens generados hasta el momento
     */
    private void processSegmentCodepoint(int codePoint, LinkedList<RleToken> tokens) {
        if (!tokens.isEmpty() && tokens.getLast().codePoint() == codePoint) {
            RleToken last = tokens.removeLast();
            tokens.add(new RleToken(codePoint, last.count() + 1));
        } else {
            tokens.add(new RleToken(codePoint, 1));
        }
    }

    /**
     * Mergea el token recibido desde el buffer izquierdo con el
     * primer token de la lista cuando representan el mismo carácter.
     * En caso contrario, inserta ambos tokens respetando el orden.
     * </p>
     * IMPORTANTE: Este metodo muta la lista original
     *
     * @param current tokens del segmento actual
     * @throws InterruptedException si la espera sobre el buffer es interrumpida
     */
    private void mergeLeft(LinkedList<RleToken> current) throws InterruptedException {
        RleToken fromLeft = this.leftBorder.consumir();

        if (current.isEmpty()) {
            current.add(fromLeft);
            return;
        }

        RleToken thisLeft = current.removeFirst();

        if(thisLeft.canMergeWith(fromLeft)) {
            RleToken newToken = thisLeft.mergeWith(fromLeft);
            current.addFirst(newToken);
        } else {
            current.addFirst(thisLeft);
            current.addFirst(fromLeft);
        }
    }

    /**
     * Elimina el último token de la lista y lo publica en el buffer
     * compartido con el segmento derecho.
     *
     * @param current tokens del segmento actual
     */
    private void publishLastToRight(LinkedList<RleToken> current) {
        if(current.isEmpty()) return;

        RleToken last = current.removeLast();
        this.rightBorder.producir(last);
    }
}
