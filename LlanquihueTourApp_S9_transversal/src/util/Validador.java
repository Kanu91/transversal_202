package util;

import exception.RutInvalidoException;

import java.time.Year;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Reúne validaciones reutilizables para evitar datos vacíos o inválidos.
 */
public final class Validador {

    private static final Pattern CORREO_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private static final Pattern RUT_PATTERN =
            Pattern.compile("^[0-9]{7,8}-[0-9Kk]$");

    private Validador() {
        // Evita que la clase de utilidades sea instanciada.
    }

    public static String textoObligatorio(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nombreCampo + " es obligatorio.");
        }
        return valor.trim();
    }

    public static String validarRut(String rut) {
        String rutIngresado = textoObligatorio(rut, "El RUT");
        String rutLimpio = rutIngresado.replace(".", "")
                .replace(" ", "")
                .toUpperCase(Locale.ROOT);

        if (!RUT_PATTERN.matcher(rutLimpio).matches()) {
            throw new RutInvalidoException(
                    "El RUT debe tener un formato válido, por ejemplo 12.345.678-5."
            );
        }

        String[] partes = rutLimpio.split("-");
        String cuerpo = partes[0];
        char dvIngresado = partes[1].charAt(0);
        char dvCalculado = calcularDigitoVerificador(cuerpo);

        if (dvIngresado != dvCalculado) {
            throw new RutInvalidoException(
                    "El dígito verificador del RUT " + rutIngresado + " no es válido."
            );
        }

        return formatearRut(cuerpo, dvIngresado);
    }

    public static String validarCorreo(String correo) {
        String correoValidado = textoObligatorio(correo, "El correo");
        if (!CORREO_PATTERN.matcher(correoValidado).matches()) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
        }
        return correoValidado;
    }

    public static int enteroPositivo(int valor, String nombreCampo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(nombreCampo + " debe ser mayor que cero.");
        }
        return valor;
    }

    public static int enteroNoNegativo(int valor, String nombreCampo) {
        if (valor < 0) {
            throw new IllegalArgumentException(nombreCampo + " no puede ser negativo.");
        }
        return valor;
    }

    public static double decimalPositivo(double valor, String nombreCampo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(nombreCampo + " debe ser mayor que cero.");
        }
        return valor;
    }

    public static int validarAnioVehiculo(int anio) {
        int anioMaximo = Year.now().getValue() + 1;
        if (anio < 1990 || anio > anioMaximo) {
            throw new IllegalArgumentException(
                    "El año del vehículo debe estar entre 1990 y " + anioMaximo + "."
            );
        }
        return anio;
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;

        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }

        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return Character.forDigit(resultado, 10);
    }

    private static String formatearRut(String cuerpo, char dv) {
        StringBuilder invertido = new StringBuilder();
        int contador = 0;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            if (contador > 0 && contador % 3 == 0) {
                invertido.append('.');
            }
            invertido.append(cuerpo.charAt(i));
            contador++;
        }
        return invertido.reverse().append('-').append(dv).toString();
    }
}
