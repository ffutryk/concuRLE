package ar.edu.unq.concurle.tasks;

import java.util.LinkedList;

import ar.edu.unq.concurle.concurrency.AdministradorLlaves;
import ar.edu.unq.concurle.models.RleToken;

public class Merge extends Task{
    private AdministradorLlaves admin;

    public Merge(AdministradorLlaves admin){
        this.admin = admin;
    }

    @Override
    public void run() {
        unificarRLeTokens();
    }

    private synchronized LinkedList<RleToken> unificarRLeTokens(){
        LinkedList<RleToken> resultado = new LinkedList<>();
        while(admin.cantWoker()!= 1){
            try {
                admin.getWorkerCounter().wait();
            } catch (Exception e) {}
        }
        for (Integer key : admin.keys()) {
            resultado.addAll(admin.pedirRLeTokens(key));
        }
        return resultado;
    }
    
}
