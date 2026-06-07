package ar.edu.unq.concurle.concurrency;

public class Buffer {
    private Object [] data;
    private int inicio = 0, fin = 0, N;

    public Buffer(int tamano) { 
        N = tamano;
        data = new Object [N+1];  //Tengo N+1 porque si next(Inicio) = Fin significa que el buffer esta lleno
    }
    
    public synchronized void producir (Object x) {
        while(lleno()) {
            try{ 
                wait();
            } 
            catch(Exception e) { 
                return; 
            }
        }
        data[inicio] = x;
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
        Object result = data[fin];
        fin = next(fin);
        notifyAll();
        return result;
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
        return (i+1) % (N+1); 
    }
}