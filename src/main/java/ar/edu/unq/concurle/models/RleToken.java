package ar.edu.unq.concurle.models;

import ar.edu.unq.concurle.models.exceptions.DifferentCodepointOnMergeException;

import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

public record RleToken(int codePoint, int count) {
    //codePoint = el codigo del Carcter
    //count = cantidad de veces consecutivas que se repite

    @Override
    public String toString() {
        /*Proposito: Modifica el caracter en codePoint por su codigo en Unicode. Ej si tengo 'a' lo modifica a 97 */
        return "(%d,%d)".formatted(this.codePoint, this.count);
    }

    public void write(DataOutputStream out) throws IOException {
        /*Proposito: Serializa codePoint y count de manera consecutiva. La serializacion es pasar los nros obtenidos 
           a binario, y por simplificacion estos se muestran en Hexadecimal aunque se interprente en binario.
           Ej: a  => 97. 
               97 => 1100001   en binario      (64+32+1)
               92 => 61        en hexadecimal
        */
        out.writeInt(codePoint);           //Escribe codePoint en Hexa
        out.writeInt(count);               //Escribe count en Hexa
    }

    public static RleToken read(ByteBuffer buffer) {
        /*Proposito: Toma 4 bytes de manera consecutiva y los interpreta como int. Para crear un token tomaria
           8 bytes, donde los primero 4 es codePoint y los otros 4 es count.

        Nota: Es la operacion contraria a write, lee binario y lo transforma a int (representacion del codePoint)
        */
        return new RleToken(
                buffer.getInt(),
                buffer.getInt()
        );
    }

    public String decode() {
        /*Proposito: Reconstruye el token a un string. Interpreta el caracter de codePoint y lo escribe 
            tanta veces como aparece en la interpretacion de count.
            Ej: RleToken(97, 5) => aaaaa
        */ 
        return Character.toString(this.codePoint).repeat(this.count);
    }

    public RleToken mergeWith(RleToken token) {
        /*Proposito: Si el token pasado por parametro tiene mi mismo caracter entonces sumo
            mi cantidad con la suya para unificar. Caso contrario, si son distintos entonces
            se lanza una excepcion. 
        */
        if(!canMergeWith(token)) throw new DifferentCodepointOnMergeException(this, token);

        return new RleToken(this.codePoint, this.count + token.count);
    }

    public boolean canMergeWith(RleToken token) {
        /*Proposito: Indica si dos tokens representan el mismo carácter.*/
        return this.codePoint == token.codePoint;
    }
}
