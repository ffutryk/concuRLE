package ar.edu.unq.concurle.services.interfaces;

import ar.edu.unq.concurle.tasks.Task;

import java.io.IOException;
import java.util.List;

public interface RleStrategy<I, T extends Task, R> {
    I read(String filePath) throws IOException;
    List<T> createTasks(I inputData);
    R extractResults(List<T> tasks);
    void write(String filePath, R result) throws IOException;
}
