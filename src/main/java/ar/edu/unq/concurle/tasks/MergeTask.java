package ar.edu.unq.concurle.tasks;

import java.util.List;

import ar.edu.unq.concurle.concurrency.PromiseTokens;
import ar.edu.unq.concurle.concurrency.interfaces.FutureTokens;
import ar.edu.unq.concurle.models.RleToken;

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

public class MergeTask extends Task {

    FutureTokens  leftResult;
    FutureTokens  rightResult;
    PromiseTokens result = new PromiseTokens();;

    public MergeTask(FutureTokens leftResult, FutureTokens rightResult) {
        this.leftResult  = leftResult;
        this.rightResult = rightResult;
    }

    @Override
    public void run() {
        List<RleToken> leftSide  = leftResult.await();
        List<RleToken> rightSide = rightResult.await();
        
        RleToken mergable = leftSide.removeLast();

        if (mergable.canMergeWith(rightSide.getFirst())) {
            RleToken merger       = rightSide.removeFirst();
            RleToken mergedResult = mergable.mergeWith(merger);
            leftSide.addLast(mergedResult);
            leftSide.addAll(rightSide);
        } else {
            leftSide.addLast(mergable);
            leftSide.addAll(rightSide);
        }

        this.result.set(leftSide);
    }
    
    public FutureTokens getResult() {
        return result;
    }
}