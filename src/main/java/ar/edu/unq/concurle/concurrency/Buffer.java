package ar.edu.unq.concurle.concurrency;

import ar.edu.unq.concurle.tasks.Task;

public class Buffer {
    private Task[] buffer;
    private int inicio = 0, fin = 0;


    /**
     * Crea un buffer con la capacidad indicada. Internamente se reserva una posición adicional 
     * para poder distinguir entre los estados de buffer lleno y buffer vacío.
     *
     * @param size cantidad máxima de tareas que puede almacenar el buffer.
     */
    public Buffer(int size) {
        /*Obs: si next(inicio) == Fin significa que el buffer esta lleno */
        buffer = new Task[size+1];
    }
    

    /**
     * Inserta una tarea en el buffer. Si el buffer está lleno, el hilo productor permanece bloqueado
     * hasta que un consumidor libere espacio.
     *
     * @param task tarea a insertar.
     */
    public synchronized void producir (Task task) {
        while(lleno()) {
            try{ 
                wait();
            } 
            catch(Exception e) { 
                return; 
            }
        }
        buffer[inicio] = task;
        inicio = next(inicio);       //Aca paso al siguiente  
        notifyAll();
    }


     /**
     * Obtiene y elimina la próxima tarea disponible del buffer. Si el buffer está vacío, el hilo 
     * consumidor permanece bloqueado hasta que un productor agregue una nueva tarea.
     *
     * @return la tarea consumida.
     */
    public synchronized Task consumir() {
        while(vacio()) {
            try{ 
                wait();
            } 
            catch(Exception e) {} // Se ignora la excepción y se continúa esperando.
        }
        Task task = buffer[fin];
        fin = next(fin);
        notifyAll();
        return task;
    }


    /**
     * Indica si el buffer no contiene elementos.
     *
     * @return True si el buffer está vacío, False en caso contrario.
     */
    private boolean vacio() { 
        return inicio == fin; 
    }


    /**
     * Indica si el buffer alcanzó su capacidad máxima. El buffer se considera lleno cuando la 
     * siguiente posición de inicio coincide con la posición de fin.
     *
     * @return True si el buffer está lleno, False en caso contrario.
     */
    private boolean lleno() { 
        // Cuando completo el buffer tengo a inicio en N+1 y a fin en 0. 
        // Entonces cuando tenga next(inicio) este va a ser igual a fin, por lo que el buffer se lleno
        // Cuando consuma, fin va a ser next(fin), entonces va a haber un hueco entre next(inicio) y el ahora fin, asi sucesivamente ...
        return next(inicio) == fin; 
    }


    /**
     * Calcula la siguiente posición dentro del arreglo circular.
     *
     * @param i posición actual.
     * @return índice de la siguiente posición, considerando el comportamiento circular del buffer.
     */
    private int next(int i) { 
        return (i+1) % (buffer.length);
    }
}