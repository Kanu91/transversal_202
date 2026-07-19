package exception;

/**
 * Excepción personalizada para búsquedas de entidades inexistentes.
 */
public class EntidadNoEncontradaException extends IllegalArgumentException {

    public EntidadNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}
