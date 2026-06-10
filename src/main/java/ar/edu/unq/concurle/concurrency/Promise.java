package ar.edu.unq.concurle.concurrency;

public class Promise implements Future {
    Object  valor;
    Boolean estaModificado = false;

    @Override
    public synchronized Object await() {
        while(!estaModificado) {
            try {
                wait();
            } catch (Exception e) {
                return e;
            }
        }
        return valor;
    }

    public synchronized void set(Object x) {
        valor = x;
        estaModificado = true;
        notifyAll();
    }
}
