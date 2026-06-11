package ar.edu.unq.concurle.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.edu.unq.concurle.concurrency.ThreadPool;
import ar.edu.unq.concurle.concurrency.WorkerCounter;
import ar.edu.unq.concurle.tasks.Merge;
import ar.edu.unq.concurle.tasks.PoisonPill;
import ar.edu.unq.concurle.tasks.Slipt;

public class EncodeTest {
    WorkerCounter wc;
    ThreadPool tp;

    @BeforeEach
    void setUp(){
        wc = new WorkerCounter();
        tp = new ThreadPool(5, 6, wc);
    }

    @Test 
    void prueba(){
        String textoPrueba = "En un programa secuencial, el proceso de codificaci ́on es relativamente directo: Se\r\n" + //
                                "recorren los caracteres del archivo de texto del primero al  ́ultimo, obteniendo cada\r\n" + //
                                "codepoint, y escribiendo el codepoint m ́as la cantidad de repeticiones del caracter hasta\r\n" + //
                                "la aparici ́on del siguiente. An ́alogamente, la decodificaci ́on requiere de abrir el archivo\r\n" + //
                                "binario e ir leyendo de a 8 bytes: Los primeros 4 ser ́an el codepoint que nos dice el\r\n" + //
                                "caracter que debemos escribir, y los segundos 4 ser ́an la cantidad de veces que debemos\r\n" + //
                                "repetir el entero.";

        Slipt slipt = new Slipt(textoPrueba, tp);

        tp.launch(slipt);

        tp.launch(new Merge(tp.getAdmin()));
        for (int i = 0; i < wc.getCantWoker(); i++){
            tp.launch(new PoisonPill());
        }
        
    }
    
}
