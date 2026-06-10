package ar.edu.unq.concurle.tasks;

import java.util.LinkedList;
import java.util.List;

import ar.edu.unq.concurle.concurrency.PromiseTokens;
import ar.edu.unq.concurle.concurrency.interfaces.FutureTokens;
import ar.edu.unq.concurle.models.RleToken;

public class EncodeTask extends Task {
    private final String segment;
    private final FutureTokens leftResult;
    private final PromiseTokens result = new PromiseTokens();

    public EncodeTask(String segment, FutureTokens leftResult) {
        this.segment = segment;
        this.leftResult = leftResult;
    }

    @Override
    public void run() {
        LinkedList<RleToken> myTokens = encode(this.segment);

        if (this.leftResult != null) {
            List<RleToken> leftTokens = this.leftResult.await();
            myTokens = merge(leftTokens, myTokens);
        }

        this.result.set(myTokens);
    }

    public FutureTokens getResult() {
        return this.result;
    }

    private LinkedList<RleToken> encode(String segment) {
        LinkedList<RleToken> tokens = new LinkedList<RleToken>();

        segment.codePoints().forEach(cp -> processSegmentCodepoint(cp, tokens));

        return tokens;
    }

    private void processSegmentCodepoint(int codePoint, LinkedList<RleToken> tokens) {
        if (!tokens.isEmpty() && tokens.getLast().codePoint() == codePoint) {
            RleToken last = tokens.removeLast();
            tokens.add(new RleToken(codePoint, last.count() + 1));
        } else {
            tokens.add(new RleToken(codePoint, 1));
        }
    }

    private LinkedList<RleToken> merge(List<RleToken> left, LinkedList<RleToken> right) {
        if (left.isEmpty()) return right;
        if (right.isEmpty()) return new LinkedList<>(left);

        RleToken lastLeft = left.removeLast();
        RleToken firstRight = right.removeFirst();

        if (lastLeft.canMergeWith(firstRight)) {
            RleToken merged = lastLeft.mergeWith(firstRight);
            right.addFirst(merged);
        } else {
            right.addFirst(firstRight);
            right.addFirst(lastLeft);
        }

        LinkedList<RleToken> combined = new LinkedList<>(left);
        combined.addAll(right);

        return combined;
    }
}
