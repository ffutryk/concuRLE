package ar.edu.unq.concurle.models.exceptions;

import ar.edu.unq.concurle.models.RleToken;

public class DifferentCodepointOnMergeException extends RuntimeException {
    public DifferentCodepointOnMergeException(RleToken t1, RleToken t2) {
        super("No se pueden mergear dos RleToken con codepoints diferentes: [%d] y [%d]"
                .formatted(t1.codePoint(), t2.codePoint()));
    }
}