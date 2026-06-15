package ar.edu.unq.concurle.services.strategies;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import ar.edu.unq.concurle.concurrency.interfaces.FutureString;
import ar.edu.unq.concurle.models.Pair;
import ar.edu.unq.concurle.services.interfaces.RleStrategy;
import ar.edu.unq.concurle.tasks.DecodeTask;
import ar.edu.unq.concurle.tasks.merges.DecodeMerge;

public class RleDecodeStrategy implements RleStrategy<byte[], DecodeTask, DecodeMerge, String> {
    private final int amountWorkers;
    private List<DecodeMerge> merges = new ArrayList<DecodeMerge>();;
    private FutureString      temp   = null;

    public RleDecodeStrategy(int amountWorkers) {
        this.amountWorkers = amountWorkers;
    }

    @Override
    public byte[] read(String filePath) throws IOException {
        /*Proposito: Lee todo el archivo y lo transforma en bytes. 
                    con Paths.get(...) convierte la ruta en un path */
        File f = new File(filePath);

        if(!f.exists() || f.isDirectory()) { 
            throw new FileNotFoundException();
        }
        return Files.readAllBytes(Paths.get(filePath));
    }
    

    @Override
    public Pair<List<DecodeTask>, List<DecodeMerge>> createTasks(byte[] inputData) {
       if (inputData == null || inputData.length == 0) return new Pair<List<DecodeTask>, List<DecodeMerge>>(List.of(), List.of());
        //Divido el tamaño del archivo en 8, eso me da la cantidad de bloques. Un bloque son 8 bytes, donde esta la representacion:
        //   * primeros 4 bytes => caracter en codificacion RLE
        //   * segundos 4 bytes => cant consecutiva que aparece el caracter, tambien en codificacion RLE
        int cantBloques = inputData.length / 8;   
        int cantParaWorkers = cantBloques / amountWorkers;
        int resto = cantBloques % amountWorkers; //En caso que la division no es cero, debo repartir el resto entre workers
        
        ByteBuffer buffer = ByteBuffer.wrap(inputData);
        List<DecodeTask> tasks = new ArrayList<DecodeTask>();

        for (int w = 0; w < amountWorkers; w++) {

            int bloquesWorker = cantParaWorkers + (w < resto ? 1 : 0);
            ByteBuffer combined = ByteBuffer.allocate(bloquesWorker * 8);

            for (int b = 0; b < bloquesWorker; b++) {
                combined.putInt(buffer.getInt());         //putInt toma de 4 bytes, por eso hago 2
                combined.putInt(buffer.getInt());
            }
            //flip() sirve para colocar la posicion devuelta en 0. Sin esto la posicion es el limite del bytebuffer que se fue 
            // moviendo a medida que lo escribi con putInt()
            combined.flip(); 
            DecodeTask task = new DecodeTask(combined);
            tasks.add(task);

            addToMerge(w, task);
        }

        return new Pair<List<DecodeTask>, List<DecodeMerge>>(tasks, merges);
    }

    private void addToMerge(int index, DecodeTask task) {
        if (index == 0) {
            temp = task.getResult();
        }
        else {
            DecodeMerge mergeTask = new DecodeMerge(temp, task.getResult());
            merges.add(mergeTask);
            temp = mergeTask.getResult();
        }
    }

    @Override
    public String extractResults(Pair<List<DecodeTask>, List<DecodeMerge>> tasks) {
        if (tasks.second().isEmpty() && tasks.first().isEmpty()) {
            return "";
        } else if (tasks.second().isEmpty()) {
            return tasks.first().getLast().getResult().await();
        }

        return tasks.second().getLast().getResult().await();
    }

    @Override
    public void write(String filePath, String result) throws IOException {
        /*Proposito: Escribe el texto resultante en un archivo utilizando
                    codificación UTF-8. Si el archivo existe, se sobrescribe.*/
        Files.writeString(Paths.get(filePath), result, StandardCharsets.UTF_8);
    }
}
