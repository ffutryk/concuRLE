package ar.edu.unq.concurle.services.interfaces;

import ar.edu.unq.concurle.models.Pair;
import ar.edu.unq.concurle.tasks.Task;
import ar.edu.unq.concurle.tasks.merges.MergeTask;

import java.io.IOException;
import java.util.List;

public interface RleStrategy<I, T extends Task, TM extends MergeTask<R>, R> {
    I read(String filePath) throws IOException;
    Pair<List<T>, List<TM>> createTasks(I inputData);
    R extractResults(Pair<List<T>, List<TM>> tasks);
    void write(String filePath, R result) throws IOException;
}
