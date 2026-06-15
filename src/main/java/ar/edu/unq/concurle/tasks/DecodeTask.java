package ar.edu.unq.concurle.tasks;

import java.nio.ByteBuffer;

import ar.edu.unq.concurle.concurrency.PromiseString;
import ar.edu.unq.concurle.concurrency.interfaces.FutureString;
import ar.edu.unq.concurle.models.RleToken;

public class DecodeTask extends Task {
    private final ByteBuffer    segment;
    private final PromiseString result = new PromiseString();

    public DecodeTask(ByteBuffer segment) {
        this.segment = segment;
    }

    @Override
    public void run() {
        String myTokens = decode(this.segment);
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
