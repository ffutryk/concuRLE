package ar.edu.unq.concurle.tasks.merges;

import ar.edu.unq.concurle.concurrency.Promise;
import ar.edu.unq.concurle.concurrency.interfaces.Future;
import ar.edu.unq.concurle.tasks.Task;

/**
 * La idea de esta tarea es: 
 *  Al momento de dividir el trabajo en tareas de codificación, se crean N tareas Encode y (N-1) tareas Merge.
 *  Cada tarea merge va a mergear el resultado de la MergeTask de la EncodeTask de la izquierda con el resultado de la
 *  EncodeTask de la derecha, haciendo un efecto cascada hasta el caso base de la primer EncodeTask, donde la MergeTask
 *  va a mergear los resultados de la primer EncodeTask con la segunda EncodeTask.
 * 
 *  El objetivo de hacerlo de esta forma es generar una especie de foldl de MergeTasks, asi se encolan en el buffer desde 
 *  el caso base hasta el final. Pense en encolarlos de esta forma para evitar problemas de que no hayan suficientes Workers
 *  para resolver todas las MergeTasks. Como resuelvo de izq a der, voy liberando Workers mientras trabajo.
 */

public abstract class MergeTask<T> extends Task {

    Future<T>  leftPromise;
    Future<T>  rightPromise;
    Promise<T> result;

    public MergeTask(Future<T> leftPromise, Future<T> rightPromise) {
        this.leftPromise  = leftPromise;
        this.rightPromise = rightPromise;

    }

    protected abstract T mergeHook();

    @Override
    public void run() {
        T merged = this.mergeHook();

        this.result.set(merged);
    }

    public Future<T> getResult() {
        return result;
    }
}