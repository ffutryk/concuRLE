package ar.edu.unq.concurle;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import com.opencsv.CSVWriter;

import ar.edu.unq.concurle.services.RleService;

public class BenchmarkRunner {
    private static final String[] paths = {"input/small"
                                         , "input/medium"
                                         , "input/large"};

    public static void main(String[] args) {
        RleService service = new RleService(3, 3);
        long timePassed = -1;

        try {
            initializeCSV();

            for (String p : paths) {
                timePassed = service.record(p, "output.csv");
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Tiempo: " + timePassed / 1_000_000.0 + "ms");
    }

    public static void initializeCSV() throws IOException {
        File file = new File("output.csv");

        if(file.exists()) {
            CSVWriter out = new CSVWriter(new FileWriter(file, true));
            String[] text = {"===== NEW EXECUTION ====="};
            out.writeNext(text);
            out.close();
        } else {
            CSVWriter out = new CSVWriter(new FileWriter(file));
            String[] text = {"path","mode","elapsed_time","threads"};
            out.writeNext(text);
            out.close();
        }
    }
}
