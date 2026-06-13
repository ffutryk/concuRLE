package ar.edu.unq.concurle.tasks.merges;

import java.util.List;

import ar.edu.unq.concurle.concurrency.PromiseTokens;
import ar.edu.unq.concurle.concurrency.interfaces.FutureTokens;
import ar.edu.unq.concurle.models.RleToken;

public class EncodeMerge extends MergeTask<List<RleToken>> {

    public EncodeMerge(FutureTokens leftPromise, FutureTokens rightPromise) {
        super(leftPromise, rightPromise);
        this.result = new PromiseTokens();
    }

    @Override
    protected List<RleToken> mergeHook() {
        List<RleToken> leftResult  = leftPromise.await();
        List<RleToken> rightResult = rightPromise.await();
        
        if(leftResult.isEmpty()) return rightResult;
        if(rightResult.isEmpty()) return leftResult;

        RleToken mergable = leftResult.removeLast();

        if (mergable.canMergeWith(rightResult.getFirst())) {
            RleToken merger       = rightResult.removeFirst();
            RleToken mergedResult = mergable.mergeWith(merger);
            leftResult.addLast(mergedResult);
            leftResult.addAll(rightResult);
        } else {
            leftResult.addLast(mergable);
            leftResult.addAll(rightResult);
        }

        return leftResult;
    }

    @Override
    public FutureTokens getResult() {
        return (FutureTokens) result;
    }
    
}
