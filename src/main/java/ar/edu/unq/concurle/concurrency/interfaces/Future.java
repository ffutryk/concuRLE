package ar.edu.unq.concurle.concurrency.interfaces;

public interface Future<T> {
    T await();
}
