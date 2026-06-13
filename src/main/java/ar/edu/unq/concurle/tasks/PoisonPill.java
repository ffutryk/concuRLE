package ar.edu.unq.concurle.tasks;

import ar.edu.unq.concurle.tasks.exceptions.PoisonPillException;

public class PoisonPill extends Task {
    /**
     * Tarea utilizada para notificar a un worker que debe detenerse.
     *
     * @throws PoisonPillException cuando la tarea es ejecutada.
     */
    @Override
    public void run() {
        throw new PoisonPillException();
    }
}
