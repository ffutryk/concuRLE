package ar.edu.unq.concurle.tasks.exceptions;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class PoisonPillException extends RuntimeException {
    public PoisonPillException(String message) {
        super(message);
    }
}
