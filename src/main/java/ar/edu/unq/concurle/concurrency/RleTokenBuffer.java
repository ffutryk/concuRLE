package ar.edu.unq.concurle.concurrency;

import ar.edu.unq.concurle.models.RleToken;

/**
 * Buffer sincronizado para intercambiar un único RleToken entre hilos productores y consumidores.
 * Implementa un mecanismo simple de comunicación utilizando los métodos wait() y notify() para 
 * coordinar el acceso concurrente al token almacenado
 */
public class RleTokenBuffer {
    private RleToken token; // Token almacenado en el buffer.


    /**
     * Almacena un token en el buffer y notifica a un hilo consumidor que puede estar esperando por el.
     *
     * @param token token a almacenar.
     */
    public synchronized void producir(RleToken token) {
        this.token = token;
        notify();
    }


    /**
     * Obtiene el token almacenado en el buffer. Si no hay ningún token disponible, el hilo consumidor
     * permanece bloqueado hasta que un productor almacene uno.
     *
     * @return el token disponible en el buffer.
     * @throws InterruptedException si el hilo es interrumpido mientras espera.
     */
    public synchronized RleToken consumir() throws InterruptedException {
        while (this.token == null) {
            wait();
        }
        return this.token;
    }
}