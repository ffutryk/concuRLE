package ar.edu.unq.concurle.services;

import ar.edu.unq.concurle.concurrency.ThreadPool;
import ar.edu.unq.concurle.concurrency.WorkerCounter;
import ar.edu.unq.concurle.services.interfaces.RleStrategy;
import ar.edu.unq.concurle.services.strategies.BenchmarkStrategy;
import ar.edu.unq.concurle.services.strategies.RleDecodeStrategy;
import ar.edu.unq.concurle.services.strategies.RleEncodeStrategy;
import ar.edu.unq.concurle.tasks.Task;

import java.io.IOException;
import java.util.List;

public class RleService {
    private final int bufferSize;
    private final int amountWorkers;

    public RleService(int amountWorkers, int bufferSize) {
        this.bufferSize = bufferSize;
        this.amountWorkers = amountWorkers;
    }

    public long encode(String inputFile, String outputFile)
            throws IOException, InterruptedException {
        RleEncodeStrategy strategy = new RleEncodeStrategy(this.amountWorkers);
        return execute(strategy, inputFile, outputFile);
    }

    public long decode(String inputFile, String outputFile)
            throws IOException, InterruptedException {
        RleDecodeStrategy strategy = new RleDecodeStrategy(this.amountWorkers);
        return execute(strategy, inputFile, outputFile);
    }

    public long record(String inputFile, String outputFile) 
            throws IOException, InterruptedException {
        BenchmarkStrategy strategy = new BenchmarkStrategy();
        return execute(strategy, inputFile, outputFile);
    }

    private <I, T extends Task, R> long execute(RleStrategy<I, T, R> strategy, String inputFile, String outputFile)
            throws IOException, InterruptedException {
        I inputData = strategy.read(inputFile);
        
        WorkerCounter counter = new WorkerCounter();
        ThreadPool pool = new ThreadPool(bufferSize, amountWorkers, counter);

        long start = System.nanoTime();

        List<T> tasks = strategy.createTasks(inputData);

        for (T task : tasks) {
            pool.launch(task);
        }

        pool.stop();
        counter.await();

        R result = strategy.extractResults(tasks);
        strategy.write(outputFile, result);

        long elapsed = System.nanoTime() - start; //System.out.println("Tiempo: " + elapsed / 1_000_000.0 + "ms");
        return elapsed;
    }
}
