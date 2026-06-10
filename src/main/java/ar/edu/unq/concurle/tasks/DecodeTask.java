package ar.edu.unq.concurle.tasks;

import java.nio.ByteBuffer;

import ar.edu.unq.concurle.concurrency.PromiseString;
import ar.edu.unq.concurle.concurrency.interfaces.FutureString;
import ar.edu.unq.concurle.models.RleToken;

public class DecodeTask extends Task {
    private final ByteBuffer    segment;
    private final FutureString  leftResult;
    private final PromiseString result = new PromiseString();

    public DecodeTask(ByteBuffer segment, FutureString leftResult) {
        this.segment = segment;
        this.leftResult = leftResult;
    }

    @Override
    public void run() {
        String myTokens = decode(this.segment);

        if (this.leftResult != null) {
            String leftString = leftResult.await();
            myTokens = leftString.concat(myTokens);
        }

        this.result.set(myTokens);
    }

    public FutureString getResult() {
        return this.result;
    }

    private String decode(ByteBuffer segment) {
        String tokens = new String();

        while (segment.remaining() >= 8) {
            RleToken token = RleToken.read(segment);
            tokens = tokens.concat(token.decode());
        }

        return tokens;
    }
}
