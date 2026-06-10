package ar.edu.unq.concurle.concurrency;

public class PromiseTokens<T> implements FutureTokens<T> {
    T  valor;
    Boolean estaModificado = false;

    @Override
    public synchronized T await() {
        while(!estaModificado) {
            try {
                wait();
            } catch (Exception e) {
                return null;
            }
        }
        return valor;
    }

    public synchronized void set(T x) {
        valor = x;
        estaModificado = true;
        notifyAll();
    }
}
