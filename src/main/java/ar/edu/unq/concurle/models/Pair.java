package ar.edu.unq.concurle.models;

public record Pair<A,B>(A first, B second) {
    @Override
    public String toString() {
        return "(%d,%d)".formatted(this.first, this.second);
    }
}
