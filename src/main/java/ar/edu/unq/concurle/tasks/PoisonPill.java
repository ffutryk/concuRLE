package ar.edu.unq.concurle.tasks;

import ar.edu.unq.concurle.tasks.exceptions.PoisonPillException;

public class PoisonPill extends Task {
    @Override
    public void run() {
        throw new PoisonPillException();
    }
}
