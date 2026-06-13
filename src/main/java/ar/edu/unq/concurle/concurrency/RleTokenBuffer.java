package ar.edu.unq.concurle.concurrency;

import ar.edu.unq.concurle.models.RleToken;

public class RleTokenBuffer {
    private RleToken token;

    public synchronized void producir(RleToken token) {
        this.token = token;
        notify();
    }

    public synchronized RleToken consumir() throws InterruptedException {
        while (this.token == null) {
            wait();
        }

        return this.token;
    }
}