package ar.edu.unq.concurle.models;

import ar.edu.unq.concurle.models.exceptions.DifferentCodepointOnMergeException;

import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

public record RleToken(int codePoint, int count) {
    @Override
    public String toString() {
        return "(%d,%d)".formatted(this.codePoint, this.count);
    }

    public void write(DataOutputStream out) throws IOException {
        out.writeInt(codePoint);
        out.writeInt(count);
    }

    public static RleToken read(ByteBuffer buffer) {
        return new RleToken(
                buffer.getInt(),
                buffer.getInt()
        );
    }

    public String decode() {
        return Character.toString(this.codePoint).repeat(this.count);
    }

    public RleToken mergeWith(RleToken token) {
        if(!canMergeWith(token)) throw new DifferentCodepointOnMergeException(this, token);

        return new RleToken(this.codePoint, this.count + token.count);
    }

    public boolean canMergeWith(RleToken token) {
        return this.codePoint == token.codePoint;
    }
}
