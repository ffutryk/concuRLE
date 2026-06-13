package ar.edu.unq.concurle.services.interfaces;

import ar.edu.unq.concurle.tasks.Task;

import java.io.IOException;
import java.util.List;

public interface RleStrategy<I, T extends Task, R> {
    /* I => tipo de los datos de entrada.
       T => tipo de tarea utilizada durante el procesamiento.
       R => tipo del resultado final generado por la estrategia */


     /**
     * Lee los datos de entrada desde un archivo.
     *
     * @param filePath ruta del archivo de entrada.
     * @return datos leídos desde el archivo.
     * @throws IOException si ocurre un error durante la lectura.
     */
    I read(String filePath) throws IOException;


    /**
     * Genera las tareas necesarias para procesar los datos de entrada.
     *
     * @param inputData datos a procesar.
     * @return lista de tareas generadas.
     */
    List<T> createTasks(I inputData);


    /**
     * Obtiene el resultado final a partir de las tareas ejecutadas.
     *
     * @param tasks lista de tareas procesadas.
     * @return resultado producido por la estrategia.
     */
    R extractResults(List<T> tasks);


    /**
     * Escribe el resultado en un archivo de salida.
     *
     * @param filePath ruta del archivo donde se almacenará el resultado.
     * @param result resultado a escribir.
     * @throws IOException si ocurre un error durante la escritura.
     */
    void write(String filePath, R result) throws IOException;
}
