package ar.edu.unq.concurle.tasks;

import ar.edu.unq.concurle.concurrency.RleBuffer;
import ar.edu.unq.concurle.models.RleToken;
import lombok.Getter;

import java.util.LinkedList;

public class EncodeTask extends Task {
    private final RleBuffer leftBorder;
    private final RleBuffer rightBorder;

    @Getter
    private final String segment;

    @Getter
    LinkedList<RleToken> results;

    public EncodeTask(String segment, RleBuffer leftBorder, RleBuffer rightBorder) {
        this.segment = segment;
        this.leftBorder = leftBorder;
        this.rightBorder = rightBorder;
    }

    @Override
    public void run() {
        try {
            LinkedList<RleToken> tokens = encode(this.segment);

            if(this.leftBorder != null) mergeLeft(tokens);
            if(this.rightBorder != null) publishLastToRight(tokens);

            this.results = tokens;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Algo malió sal", e);
        }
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

    private void mergeLeft(LinkedList<RleToken> current) throws InterruptedException {
        RleToken fromLeft = this.leftBorder.consumir();

        if (current.isEmpty()) {
            current.add(fromLeft);
            return;
        }

        RleToken thisLeft = current.removeFirst();

        if(thisLeft.canMergeWith(fromLeft)) {
            RleToken newToken = thisLeft.mergeWith(fromLeft);
            current.addFirst(newToken);
        } else {
            current.addFirst(thisLeft);
            current.addFirst(fromLeft);
        }
    }

    private void publishLastToRight(LinkedList<RleToken> current) {
        if(current.isEmpty()) return;

        RleToken last = current.removeLast();
        this.rightBorder.producir(last);
    }
}
