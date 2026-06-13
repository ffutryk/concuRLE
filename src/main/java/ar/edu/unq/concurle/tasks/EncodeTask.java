package ar.edu.unq.concurle.tasks;

import java.util.LinkedList;
import java.util.List;

import ar.edu.unq.concurle.concurrency.PromiseTokens;
import ar.edu.unq.concurle.concurrency.interfaces.FutureTokens;
import ar.edu.unq.concurle.models.RleToken;

public class EncodeTask extends Task {
    private final String segment;
    private final FutureTokens leftResult;
    private final PromiseTokens result = new PromiseTokens();

    /**
     * Crea una tarea encargada en codificar un segmento de texto
     * utilizando el algoritmo RLE.
     *
     * @param segment segmento de texto a codificar
     * @param leftResult resultado futuro de la codificación anterior
     */
    public EncodeTask(String segment, FutureTokens leftResult) {
        this.segment = segment;
        this.leftResult = leftResult;
    }


    /**
     * Codifica el segmento de texto asignado utilizando RLE.
     * Si existe una codificación previa, espera su finalización y
     * combina ambos resultados. Finalmente almacena la lista de
     * tokens generada en la promesa asociada.
     */
    @Override
    public void run() {
        LinkedList<RleToken> myTokens = encode(this.segment);

        if (this.leftResult != null) {
            List<RleToken> leftTokens = this.leftResult.await();
            myTokens = merge(leftTokens, myTokens);
        }

        this.result.set(myTokens);
    }


    /**
     * Devuelve el resultado futuro asociado a esta tarea.
     *
     * @return FutureTokens que contendrá los tokens generados por la codificación
     */
    public FutureTokens getResult() {
        return this.result;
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
     * Combina dos listas de tokens RLE en una única lista.
     * Si el último token de la lista izquierda y el primero de la derecha representan el 
     * mismo punto de código, ambos se fusionan en un único token antes de unir las listas.
     *
     * @param left tokens correspondientes a la lista izquierdo
     * @param right tokens correspondientes a la lista derecho
     * @return lista resultante de la combinación de ambos conjuntos de tokens
     */
    private LinkedList<RleToken> merge(List<RleToken> left, LinkedList<RleToken> right) {
        if (left.isEmpty()) return right;
        if (right.isEmpty()) return new LinkedList<>(left);

        RleToken lastLeft = left.removeLast();
        RleToken firstRight = right.removeFirst();

        if (lastLeft.canMergeWith(firstRight)) {
            RleToken merged = lastLeft.mergeWith(firstRight);
            right.addFirst(merged);
        } else {
            right.addFirst(firstRight);
            right.addFirst(lastLeft);
        }

        LinkedList<RleToken> combined = new LinkedList<>(left);
        combined.addAll(right);

        return combined;
    }
}
