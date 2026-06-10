package ar.edu.unq.concurle.concurrency;

import ar.edu.unq.concurle.concurrency.interfaces.Future;

public class Promise<T> implements Future<T> {
    T       valor;
    Boolean estaModificado = false;

    @Override
    public synchronized T await() {
        while(!estaModificado) {
            try {
                wait();
            } catch (Exception e) {}
        }
        return valor;
    }

    public synchronized void set(T x) {
        valor = x;
        estaModificado = true;
        notifyAll();
    }
}
