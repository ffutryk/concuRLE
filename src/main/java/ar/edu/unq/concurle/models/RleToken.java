package ar.edu.unq.concurle.models;

import ar.edu.unq.concurle.models.exceptions.DifferentCodepointOnMergeException;

import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Representa un token utilizado en compresión RLE (Run-Length Encoding).
 *
 * @param codePoint código Unicode del carácter representado.
 * @param count cantidad de repeticiones consecutivas del carácter.
 */
public record RleToken(int codePoint, int count) {

    /**
     * Devuelve una representación textual del token en formato (codePoint,count).
     * @return representación textual del token.
     */
    @Override
    public String toString() {
        /*Nota: Por ejemplo, un token que represente el carácter 'a' (código Unicode 97) repetido 5 
        veces se mostrará como: (97,5)}*/
        return "(%d,%d)".formatted(this.codePoint, this.count);
    }


    /**
     * Serializa el token escribiendo primero el codePoint y luego el count en el flujo de salida.
     *
     * @param out flujo de salida donde se escribirá el token.
     * @throws IOException si ocurre un error durante la escritura.
     */
    public void write(DataOutputStream out) throws IOException {
        /*Cada valor se escribe como un entero de 4 bytes utilizando el formato definido por 
        DataOutputStream.writeInt(int)*/
        out.writeInt(codePoint);             //4 bytes de codePoint
        out.writeInt(count);                 //4 bytes de count
    }


    /**
     * Deserializa un token a partir de un buffer de bytes. Para hacerlo Lee dos enteros consecutivos 
     * de 4 bytes cada uno:
            * primero corresponde al codePoint
            * segundo corresponde al count
     *
     * @param buffer buffer desde el cual se leerán los datos.
     * @return el token reconstruido a partir del buffer.
     */
    public static RleToken read(ByteBuffer buffer) {
        /*Obs: Esta operación es la inversa de write(DataOutputStream)*/
        return new RleToken(
                buffer.getInt(),
                buffer.getInt()
        );
    }


    /**
     * Decodifica el token reconstruyendo la secuencia de caracteres que representa.
     *
     * @return cadena resultante de repetir el carácter indicado por codePoint exactamente count veces.
     */
    public String decode() {
        /*Nota: Por ejemplo, un token (97,5) generará la cadena "aaaaa" */
        return Character.toString(this.codePoint).repeat(this.count);
    }


    /**
     * Combina este token con otro que represente el mismo carácter. Si ambos tokens poseen el mismo codePoint,
     * se devuelve un nuevo token cuya cantidad de repeticiones es la suma de ambos contadores.
     *
     * @param token token a combinar.
     * @return un nuevo token con la suma de las repeticiones.
     * @throws DifferentCodepointOnMergeException si los tokens representan caracteres diferentes.
     */
    public RleToken mergeWith(RleToken token) {
        if(!canMergeWith(token)) throw new DifferentCodepointOnMergeException(this, token);

        return new RleToken(this.codePoint, this.count + token.count);
    }


    /**
     * Indica si token recibido puede combinarse con otro. Dos tokens pueden combinarse cuando representan 
     * el mismo carácter, es decir, cuando poseen el mismo codePoint
     *
     * @param token token a evaluar.
     * @return True si ambos tokens representan el mismo carácter; False en caso contrario.
     */
    public boolean canMergeWith(RleToken token) {
        return this.codePoint == token.codePoint;
    }
}
