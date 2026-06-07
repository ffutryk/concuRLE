package ar.edu.unq.concurle.concurrency;

import ar.edu.unq.concurle.tasks.Task;

public class Buffer {
    private Task[] buffer;
    private int inicio = 0, fin = 0;

    public Buffer(int size) {
        buffer = new Task[size+1];  //Tengo N+1 porque si next(Inicio) = Fin significa que el buffer esta lleno
    }
    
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

    public synchronized Object consumir() {
        while(vacio()) {
            try{ 
                wait();
            } 
            catch(Exception e) {} //No hace nada
        }
        Task task = buffer[fin];
        fin = next(fin);
        notifyAll();
        return task;
    }

    private boolean vacio() { 
        return inicio == fin; 
    }

    private boolean lleno() { 
        // Cuando completo el buffer tengo a inicio en N+1 y a fin en 0. 
        // Entonces cuando tenga next(inicio) este va a ser igual a fin, por lo que el buffer se lleno
        // Cuando consuma, fin va a ser next(fin), entonces va a haber un hueco entre next(inicio) y el ahora fin, asi sucesivamente ...
        return next(inicio) == fin; 
    }

    private int next(int i) { 
        return (i+1) % (buffer.length+1);
    }
}