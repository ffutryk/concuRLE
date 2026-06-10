package ar.edu.unq.concurle.tasks;

import java.util.Collections;
import java.util.LinkedList;
import java.util.Map;

import ar.edu.unq.concurle.concurrency.PromiseTokens;
import ar.edu.unq.concurle.models.RleToken;
import ar.edu.unq.concurle.models.exceptions.DifferentCodepointOnMergeException;

public class Encode extends Task {
    private String texto;
    private int idTexto;
    private Map<Integer, PromiseTokens<LinkedList<RleToken>>> map;

    public Encode(String texto, int id, Map<Integer, PromiseTokens<LinkedList<RleToken>>> map){
        this.texto = texto;
        idTexto = id;        //Para ordenar el texto, cada segmento de texto le asigno un id
        this.map = map;
    }

    @Override
    public void run() {
        Par<LinkedList<RleToken>, RleToken> tokensPar = interpretarTokens();

        LinkedList<RleToken> tokens = tokensPar.firts();
        RleToken ultimoToken = tokensPar.second();

        map.get(idTexto).set(tokens); //Publico mi clave con los tokens pero sin el ultimo caracter.

        unificarTokens(tokens, ultimoToken);
    }

    private void unificarTokens(LinkedList<RleToken> tokens, RleToken ultimoToken){
        /*Proposito: Verifica si ultimoToken puede unificarse con el primer elemento de la sig lista de tokens. 
        Luego lo agrega en tokens y publica su nueva version
            *Si se puede unificar entonces a resultado le quito su primer elemento y publico su nueva version.
            *Si no se puede unificar dejo resultado como esta.
        */
        Integer ultimoId = Collections.max(map.keySet()); //Consigo

        if(idTexto != ultimoId){
            LinkedList<RleToken> resultado = map.get(idTexto+1).await();
            try {
                ultimoToken.mergeWith(resultado.peekLast());

                resultado.removeFirst();
                map.get(idTexto+1).set(resultado);
            } catch (DifferentCodepointOnMergeException e){}
        }
        tokens.add(ultimoToken);
        map.get(idTexto).set(tokens);
    }

    private Par<LinkedList<RleToken>, RleToken> interpretarTokens(){
        /*Proposito:Crear un Par (a, b) donde :
            * a => es una LinkedList que guarda el texto en formato RleToken.
            * b => es el ultimo RLe Token que no se agrega a la LinkedList
        Nota: Cuando finalice el for el ultimo caracter = anterior, y como el bucle termina no lo agrega.*/

        LinkedList<RleToken> textoEnHexa = new LinkedList<>();
        RleToken anterior = null;

        for(char caracter : texto.toCharArray()){
            RleToken actual = new RleToken(caracter, 1);
            if(anterior != null){
                try {
                    actual.mergeWith(anterior);
                } catch (DifferentCodepointOnMergeException e) {
                    textoEnHexa.add(anterior);
                }
            }
            anterior = actual;
        };
        return new Par<>(textoEnHexa, anterior);
    }

    private record Par<A, B>(A firts, B second) {}
    
}

