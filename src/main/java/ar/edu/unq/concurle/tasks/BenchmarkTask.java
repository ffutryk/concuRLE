package ar.edu.unq.concurle.tasks;

import java.io.IOException;

import ar.edu.unq.concurle.concurrency.Promise;
import ar.edu.unq.concurle.concurrency.interfaces.Future;
import ar.edu.unq.concurle.models.CSVRow;
import ar.edu.unq.concurle.services.RleService;

public class BenchmarkTask extends Task {

    String mode;
    String input;
    String output;
    int workers;
    int bufferSize;
    Promise<CSVRow> result = new Promise<>();

    public BenchmarkTask(String mode, String input, String output, int workers, int bufferSize) {
        this.mode = mode;
        this.input = input;
        this.output = output;
        this.workers = workers;
        this.bufferSize = bufferSize;
    }

    public Future<CSVRow> getResult() {
        return this.result;
    }

    @Override
    public void run() {
        RleService service = new RleService(workers, bufferSize);
        Long timePassed = null;

        try {
            switch (mode.toLowerCase()) {
                case "encode" -> timePassed = service.encode(input, output);
                case "decode" -> timePassed = service.decode(input, output);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        this.result.set(new CSVRow(input, mode, timePassed, workers));
    }

}
