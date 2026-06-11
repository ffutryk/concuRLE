package ar.edu.unq.concurle.tasks;

import ar.edu.unq.concurle.concurrency.ThreadPool;

public class Slipt extends Task {
    private String texto;
    private ThreadPool tp;

    public Slipt(String text, ThreadPool tp){
        texto = text;
        this.tp = tp;
    }

    @Override
    public void run() {
        int partes = tp.getAdmin().cantWoker();         //Cantidad de partes que voy a dividir el texto
        int div = texto.length() / partes;              //resultado de la division
        int resto = texto.length() % partes;    

        int inicio = 0;

        for (int i = 0; i < partes; i++) {
            int tam = div + (i < resto ? 1 : 0);   //tam es la cantidad de caracteres que ocupa la parte
            int fin = inicio + tam;

            tp.launch( new Encode(texto.substring(inicio, fin), i, tp.getAdmin()));
            inicio = fin;
        }
    }
    
}
