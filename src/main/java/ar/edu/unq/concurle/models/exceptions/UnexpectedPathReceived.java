package ar.edu.unq.concurle.models.exceptions;

/**
 * Excepción lanzada cuando se recibe una ruta (path) que no cumple con el formato esperado.
 *
 * Obs: Se utiliza específicamente cuando se esperaba que la ruta contuviera la palabra "input", 
 * pero se recibió una diferente.
 */
public class UnexpectedPathReceived extends RuntimeException {


    /**
     * Crea una nueva excepción indicando la ruta inválida recibida.
     *
     * @param path ruta recibida que no cumple con el formato esperado.
     */
    public UnexpectedPathReceived(String path) {
        super("Esperaba un path con la palabra input, pero obtuve "+path);
    }
}
