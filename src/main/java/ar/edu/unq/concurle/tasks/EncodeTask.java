package ar.edu.unq.concurle.tasks;

import java.util.LinkedList;

import ar.edu.unq.concurle.concurrency.PromiseTokens;
import ar.edu.unq.concurle.concurrency.interfaces.FutureTokens;
import ar.edu.unq.concurle.models.RleToken;

public class EncodeTask extends Task {

    String        segment;
    PromiseTokens result = new PromiseTokens();

    public EncodeTask(String segment) {
        this.segment = segment;
    }

    @Override
    public void run() {
        LinkedList<RleToken> tokens = encode(this.segment);
        this.result.set(tokens);
    }
    
    public FutureTokens getResult() {
        return result;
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
}
