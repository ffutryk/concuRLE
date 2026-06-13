package ar.edu.unq.concurle.services.strategies;

import ar.edu.unq.concurle.concurrency.interfaces.FutureTokens;
import ar.edu.unq.concurle.models.RleToken;
import ar.edu.unq.concurle.services.interfaces.RleStrategy;
import ar.edu.unq.concurle.tasks.EncodeTask;
import ar.edu.unq.concurle.tasks.merges.EncodeMerge;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedList;
import java.util.List;

public class RleEncodeStrategy implements RleStrategy<String, EncodeTask, EncodeMerge, List<RleToken>> {
    private final int amountWorkers;
    private List<EncodeMerge> merges = new LinkedList<EncodeMerge>();

    public RleEncodeStrategy(int amountWorkers) {
        this.amountWorkers = amountWorkers;
    }

    @Override
    public String read(String filePath) throws IOException {
        return Files.readString(Paths.get(filePath), StandardCharsets.UTF_8);
    }

    @Override
    public List<EncodeTask> createTasks(String input) {
        if (input == null || input.isEmpty()) return new LinkedList<>();

        int segmentSize = Math.max(1, input.length() / this.amountWorkers);

        List<EncodeTask> tasks = new LinkedList<>();
        FutureTokens temp = null;
        int totalLength = input.length();

        for (int i = 0; i < totalLength; i += segmentSize) {
            int end = Math.min(i + segmentSize, totalLength);
            String segment = input.substring(i, end);

            EncodeTask task = new EncodeTask(segment);
            tasks.add(task);

            if (i == 0) {
                temp = task.getResult();
            }
            else {
                EncodeMerge mergeTask = new EncodeMerge(temp, task.getResult());
                merges.add(mergeTask);
                temp = mergeTask.getResult();
            } 
        }

        return tasks;
    }

    @Override
    public List<RleToken> extractResults(List<EncodeTask> tasks) {
        if (tasks.isEmpty()) {
            return List.of();
        }

        return tasks.getLast().getResult().await();
    }

    @Override
    public void write(String filePath, List<RleToken> result) throws IOException {
        DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(
                        Files.newOutputStream(Paths.get(filePath))
                )
        );

        for (RleToken token : result) token.write(out);
        out.close();
    }

    @Override
    public List<EncodeMerge> getTasks(String inputData) {
        return merges;
    }
}
