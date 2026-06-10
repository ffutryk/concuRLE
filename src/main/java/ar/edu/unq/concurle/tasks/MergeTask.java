package ar.edu.unq.concurle.tasks;

import java.util.List;

import ar.edu.unq.concurle.concurrency.PromiseTokens;
import ar.edu.unq.concurle.concurrency.interfaces.FutureTokens;
import ar.edu.unq.concurle.models.RleToken;

public class MergeTask extends Task {

    FutureTokens  leftResult;
    FutureTokens  rightResult;
    PromiseTokens result;

    public MergeTask(FutureTokens leftResult, FutureTokens rightResult) {
        this.leftResult = leftResult;
        this.rightResult = rightResult;
        this.result = new PromiseTokens();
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