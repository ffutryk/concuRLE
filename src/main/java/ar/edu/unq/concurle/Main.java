package ar.edu.unq.concurle;

import ar.edu.unq.concurle.services.RleService;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        String mode = args[0];
        String input = args[1];
        String output = args[2];
        int workers = Integer.parseInt(args[3]);
        int bufferSize = Integer.parseInt(args[4]);

        RleService service = new RleService(workers, bufferSize);

        try {
            long timePassed = switch (mode.toLowerCase()) {
                case "encode" -> service.encode(input, output);
                case "decode" -> service.decode(input, output);
                default -> throw new RuntimeException("El modo ingresado no es valido");
            };

            System.out.println("Tiempo: " + timePassed / 1_000_000.0 + "ms");
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}