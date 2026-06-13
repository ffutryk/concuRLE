package ar.edu.unq.concurle.services.strategies;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedList;
import java.util.List;

import com.opencsv.CSVWriter;

import ar.edu.unq.concurle.models.CSVRow;
import ar.edu.unq.concurle.services.interfaces.RleStrategy;
import ar.edu.unq.concurle.tasks.BenchmarkTask;

public class BenchmarkStrategy implements RleStrategy<List<Path>, BenchmarkTask, List<CSVRow>> {

    private static String getFileExtension(File file) {
        String fileName = file.getName();
        int index = fileName.lastIndexOf('.');

        if (index > 0) {
            return fileName.substring(index + 1);
        } else {
            return "";
        }
    }

    private List<BenchmarkTask> createTaskForFile(String mode, String path, long fileSize) {
        LinkedList<BenchmarkTask> res = new LinkedList<BenchmarkTask>();
        
        for(int i = 16; i >= 1; i = i/2) {
            if (i == 2) {
                continue; // Por algun motivo no pide 2 workers
            }

            int buffer = 1;
            String tempExt = "";

            if (mode == "encode") {
                buffer = (int) Math.max(1, fileSize / i);
                tempExt = ".bin";
            } else if (mode == "decode") {
                buffer = (int) Math.max(1, fileSize / (8 * 16));
                tempExt = ".txt";
            }

            buffer *= 2; // Por si las dudas te doy el doble del buffer que deberías usar

            res.add(new BenchmarkTask(mode, path, "temp"+tempExt, i, buffer));
        }

        return res;
    }

	@Override
    public List<Path> read(String filePath) throws IOException { 
        // filePath debe ser uno entre [input/small, input/medium, input/large]
        return Files.list(Paths.get(filePath)).toList(); 
    }

    @Override
    public List<BenchmarkTask> createTasks(List<Path> inputData) {
        // Yo creo todas las tasks
        if (inputData == null || inputData.isEmpty()) return new LinkedList<>();

        LinkedList<BenchmarkTask> tasks = new LinkedList<BenchmarkTask>();

        for (Path path : inputData) {
            File file = path.toFile();
            if(file.exists() && !file.isDirectory()) {
                switch (getFileExtension(file)) {
                    case "txt":
                        tasks.addAll(createTaskForFile("encode", file.getPath(), file.length()));
                        break;
                    case "bin":
                        tasks.addAll(createTaskForFile("decode", file.getPath(),  file.length()));
                        break;
                    default:
                        break;
                }
            }
        }

        return tasks;
    }

    @Override
    public List<CSVRow> extractResults(List<BenchmarkTask> tasks) {
        if (tasks.isEmpty()) {
            return List.of();
        }

        LinkedList<CSVRow> data = new LinkedList<CSVRow>();

        for (BenchmarkTask t : tasks) {
            data.add(t.getResult().await());
        }

        return data;
    }

    @Override
    public void write(String filePath, List<CSVRow> result) throws IOException {
        CSVWriter out = new CSVWriter(
            new FileWriter(
                  new File(filePath)
                , true
            )
        );
        
        for (CSVRow row : result) {
            row.write(out);
        }
        out.close();
    }
}
