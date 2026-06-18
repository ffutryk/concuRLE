package ar.edu.unq.concurle.models.exceptions;

import ar.edu.unq.concurle.models.RleToken;

/**
 * Excepción lanzada cuando se intenta combinar (mergear) dos RleToken que representan caracteres diferentes.
 *
 * Obs: Dos tokens RLE solo pueden unificarse si poseen el mismo codePoint. En caso contrario, esta excepción 
 * indica que la operación no es válida.
 */
public class DifferentCodepointOnMergeException extends RuntimeException {


    /**
     * Crea una nueva excepción indicando los tokens incompatibles.
     *
     * @param t1 primer token involucrado en la operación de merge.
     * @param t2 segundo token involucrado en la operación de merge.
     */
    public DifferentCodepointOnMergeException(RleToken t1, RleToken t2) {
        super("No se pueden mergear dos RleToken con codepoints diferentes: [%d] y [%d]"
                .formatted(t1.codePoint(), t2.codePoint()));
    }
}