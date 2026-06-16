package ar.edu.unq.concurle;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import com.opencsv.CSVWriter;

import ar.edu.unq.concurle.services.RleService;

public class BenchmarkRunner {
    private static final int warmupPerSide = 50;

    public static void main(String[] args) {
        try {
            initializeCSV();

            // Warmups
            for (int i = 0; i < warmupPerSide; i++) {
                executeTask("input/large/low.txt", "txt", false);
            }
            for (int i = 0; i < warmupPerSide; i++) {
                executeTask("input/large/low.bin", "bin", false);
            }


            for (String path : getFilesFromRoot()) {
                String ext = path.substring(path.lastIndexOf('.') + 1); 

                executeTask(path, ext, true);
            }

            Files.deleteIfExists(Paths.get("temp.txt"));
            Files.deleteIfExists(Paths.get("temp.bin"));
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        } 
    }

    private static void executeTask(String path, String ext, boolean shouldWrite) throws IOException, InterruptedException {
        for(int i = 16; i >= 1; i = i/2) {
            if (i == 2) {
                continue; // Por algun motivo no pide 2 workers
            }

            String tempExt = ext.equals("txt") ? ".bin" : ".txt";
            String mode    = ext.equals("txt") ? "encode" : "decode";

            //System.out.println(ext.equals("txt") + " " + tempExt + " " + mode + " "+ i);
            task(mode, path, "temp"+tempExt, i, 128, shouldWrite);
        }
    }

    private static List<String> getFilesFromRoot() throws IOException {
        Path root = Paths.get("input");

        if (!Files.isDirectory(root)) {
            return List.of();
        }

        return Files.walk(root, 2)
                .filter(Files::isRegularFile)
                .map(Path::toString)
                .collect(Collectors.toList());
    }

    private static void task(String mode, String input, String output, int workers, int bufferSize, boolean shouldWrite) throws IOException, InterruptedException {
        RleService service = new RleService(workers, bufferSize);

        long timePassed = switch (mode.toLowerCase()) {
            case "encode" -> service.encode(input, output);
            case "decode" -> service.decode(input, output);
            default -> throw new RuntimeException("El modo ingresado no es valido");
        };

        if(shouldWrite) {
            writeOutput(mode, input, workers, timePassed); 
        }
    }

    private static void writeOutput(String mode, String input, int workers, long timePassed) throws IOException {
        // Lo hago asi para asegurarme que termine de escribir antes de pasar al siguiente
        // ya que cierro el writer al terminar este metodo.
        CSVWriter out = new CSVWriter(
            new FileWriter(
                new File("output.csv")
                , true
            )
        );
        out.writeNext(new String[]{input, mode, (timePassed / 1_000_000.0)+"", workers+""});
        out.close();
    }

    private static void initializeCSV() throws IOException {
        File file = new File("output.csv");

        if(file.exists()) {
            CSVWriter out = new CSVWriter(new FileWriter(file, true));
            String[] text = {"===== NEW EXECUTION =====","","",""};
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
