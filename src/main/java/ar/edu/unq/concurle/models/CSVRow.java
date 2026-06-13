package ar.edu.unq.concurle.models;

import java.io.IOException;

import com.opencsv.CSVWriter;

import ar.edu.unq.concurle.models.exceptions.UnexpectedPathReceived;

public record CSVRow(String path, String mode, long time, int threads) {
    public void write(CSVWriter out) throws IOException {
        int pos = path.indexOf("input/");

        if (pos == -1) {
            throw new UnexpectedPathReceived(path);
        }

        String result = path.substring(pos + "input".length());

        String[] row = { result, mode, (time / 1_000_000.0 + "ms"), (threads + "")};
        out.writeNext(row);
    }
}
