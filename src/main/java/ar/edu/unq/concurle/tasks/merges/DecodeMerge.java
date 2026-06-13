package ar.edu.unq.concurle.tasks.merges;

import ar.edu.unq.concurle.concurrency.PromiseString;
import ar.edu.unq.concurle.concurrency.interfaces.FutureString;

public class DecodeMerge extends MergeTask<String> {

    public DecodeMerge(FutureString leftPromise, FutureString rightPromise) {
        super(leftPromise, rightPromise);
        this.result = new PromiseString();
    }

    @Override
    protected String mergeHook() {
        String leftResult = leftPromise.await();
        String rightResult = rightPromise.await();

        String merged = leftResult.concat(rightResult);
        return merged;
    }

    @Override
    public FutureString getResult() {
        return (FutureString) result;
    }
}
