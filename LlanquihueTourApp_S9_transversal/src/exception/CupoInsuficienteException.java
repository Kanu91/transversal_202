package exception;

/**
 * Excepción personalizada para impedir sobreventas en los paquetes turísticos.
 */
public class CupoInsuficienteException extends IllegalArgumentException {

    public CupoInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
