package ar.edu.unq.concurle.tasks;

import java.util.LinkedList;
import ar.edu.unq.concurle.concurrency.AdministradorLlaves;
import ar.edu.unq.concurle.models.RleToken;
import ar.edu.unq.concurle.models.exceptions.DifferentCodepointOnMergeException;

public class Encode extends Task {
    private String texto;
    private int idTexto;
    private AdministradorLlaves admin;

    public Encode(String texto, int id, AdministradorLlaves admin){
        this.texto = texto;
        idTexto = id;        //Para ordenar el texto, cada segmento de texto le asigno un id
        this.admin = admin;
    }

    @Override
    public void run() {
        Par<LinkedList<RleToken>, RleToken> tokensPar = interpretarTokens();

        LinkedList<RleToken> tokens = tokensPar.firts();
        RleToken ultimoToken = tokensPar.second();

        admin.publicarRLeTokens(idTexto, tokens); //Publico mi clave con los tokens pero sin el ultimo caracter. 

        unificarFirstAndLastToken(tokens, ultimoToken);
    }

    private void unificarFirstAndLastToken(LinkedList<RleToken> tokens, RleToken ultimoToken){
        /*Proposito: Verifica si ultimoToken puede unificarse con el primer elemento de la sig lista de tokens. 
        Luego lo agrega en tokens y publica su nueva version
            *Si se puede unificar entonces a resultado le quito su primer elemento y publico su nueva version.
            *Si no se puede unificar dejo resultado como esta.
        */

        if(admin.haySiguienteId(idTexto)){
            LinkedList<RleToken> resultado = admin.pedirRLeTokens(idTexto+1);
            try {
                if(!resultado.isEmpty()){
                    ultimoToken.mergeWith(resultado.peekLast());

                    resultado.removeFirst();
                    admin.publicarRLeTokens(idTexto+1, resultado);
                }          
            } catch (DifferentCodepointOnMergeException e){}
        }
        tokens.add(ultimoToken);
        admin.publicarRLeTokens(idTexto, tokens);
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

