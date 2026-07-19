package exception;

/**
 * Excepción personalizada utilizada cuando un RUT no cumple el formato
 * o el dígito verificador chileno.
 */
public class RutInvalidoException extends IllegalArgumentException {

    public RutInvalidoException(String mensaje) {
        super(mensaje);
    }
}
