package ar.edu.unq.concurle.concurrency;

public class WorkerCounter {
    private int count = 0;

    /**
     * Incrementa la cantidad de Workers activos.
     *
     * @param n cantidad de Workers a agregar al contador
     */
    synchronized public void add(int n) {
        this.count += n;
    }

    /**
     * Indica que un Worker finalizó su ejecución.
     *
     * Si este Worker era el último, se despiertan todos los threads que estén esperando en {@link #await()}.
     *
     * @throws IllegalStateException si es llamado cuando no hay Workers activos en el contador.
     */
    synchronized public void done() {
        count--;
        if (count <= 0) throw new IllegalStateException("No hay Workers trabajando para indicar una finalización.");
        if(count == 1) notify();
        if(count == 0) this.notifyAll();
    }

    /**
     * Bloquea el thread actual hasta que no queden Workers activos.
     *
     * Si no hay Workers activos, retorna inmediatamente.
     *
     * @throws InterruptedException si el hilo es interrumpido mientras espera
     */
    synchronized public void await() throws InterruptedException {
        while(count > 0) wait();
    }

    public int getCantWoker(){
        return count;
    }
}
