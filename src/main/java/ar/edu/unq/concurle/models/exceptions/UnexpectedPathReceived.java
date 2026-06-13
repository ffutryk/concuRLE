package ar.edu.unq.concurle.models.exceptions;

public class UnexpectedPathReceived extends RuntimeException {
    public UnexpectedPathReceived(String path) {
        super("Esperaba un path con la palabra input, pero obtuve "+path);
    }
}
