package ar.edu.unq.concurle.tasks.exceptions;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class PoisonPillException extends RuntimeException {
    /**
     * Crea una excepción con un mensaje descriptivo.
     *
     * @param message descripción de la causa de la excepción
     */
    public PoisonPillException(String message) {
        super(message);
    }
}
