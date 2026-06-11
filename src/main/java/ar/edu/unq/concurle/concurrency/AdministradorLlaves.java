package ar.edu.unq.concurle.concurrency;

import java.util.LinkedList;
import java.util.Map;
import java.util.Set;

import ar.edu.unq.concurle.models.RleToken;

public class AdministradorLlaves {
    //Como voy hay dividir el archivo por la cantidad de Workers, entonces
    // voy a tener tanta claves como workers
    private Map<Integer, LinkedList<RleToken>> map;
    private WorkerCounter contador;

    public AdministradorLlaves(Map<Integer, LinkedList<RleToken>> map, WorkerCounter counter){
        this.map = map;
        contador = counter;
    }

    public synchronized void publicarRLeTokens(Integer id, LinkedList<RleToken> tokens){
        map.put(id, tokens);
    }

    public synchronized LinkedList<RleToken> pedirRLeTokens(Integer id){
        while(!estaPublicadoId(id)){
            try {
                wait();
            } catch (Exception e) {}
        }
        notifyAll();
        return map.get(id);   
    }

    public boolean estaPublicadoId(Integer id){
        return map.get(id) == null;
    }

    public boolean haySiguienteId(Integer id){
        /*Proposito: Indica si la clave dada tiene una siguiente clave en el map.
            * Si id+1 es mayor a la cantidad de workers(claves del map) devuelve falso
            * Caso contario devuelve true */
        return contador.getCantWoker() <= id + 1;
    }

    public Set<Integer> keys(){
        return map.keySet();
    }

    public int cantWoker() {
        return contador.getCantWoker();
    }

    public WorkerCounter getWorkerCounter(){
        return contador;
    }

}



