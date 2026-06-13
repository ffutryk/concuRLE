package ar.edu.unq.concurle.tasks;

import java.util.ArrayList;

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
        ArrayList<RleToken> tokens = encode(this.segment);
        this.result.set(tokens);
    }
    
    public FutureTokens getResult() {
        return result;
    }

    private ArrayList<RleToken> encode(String segment) {
        ArrayList<RleToken> tokens = new ArrayList<RleToken>();

        segment.codePoints().forEach(cp -> processSegmentCodepoint(cp, tokens));

        return tokens;
    }

    private void processSegmentCodepoint(int codePoint, ArrayList<RleToken> tokens) {
        if (!tokens.isEmpty() && tokens.getLast().codePoint() == codePoint) {
            RleToken last = tokens.removeLast();
            tokens.add(new RleToken(codePoint, last.count() + 1));
        } else {
            tokens.add(new RleToken(codePoint, 1));
        }
    }
}
