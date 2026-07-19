package service;

import data.GestorEntidades;
import data.GestorTurismo;
import exception.EntidadNoEncontradaException;
import model.ActividadTuristica;
import model.ColaboradorExterno;
import model.GuiaTuristico;
import model.PaqueteTuristico;
import model.Vehiculo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.Locale;

/**
 * Carga paquetes y actividades desde un archivo TXT separado por punto y coma.
 */
public class CargadorPaquetesTXT {

    public int cargar(Path ruta, GestorEntidades entidades, GestorTurismo turismo) throws IOException {
        if (ruta == null || !Files.exists(ruta)) {
            throw new IOException("No se encontró el archivo de paquetes: " + ruta);
        }
        try (BufferedReader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            return procesar(lector, entidades, turismo);
        }
    }

    public int cargar(InputStream flujo, GestorEntidades entidades, GestorTurismo turismo) throws IOException {
        if (flujo == null) {
            throw new IOException("No fue posible acceder al recurso de paquetes.");
        }
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(flujo, StandardCharsets.UTF_8))) {
            return procesar(lector, entidades, turismo);
        }
    }

    private int procesar(BufferedReader lector, GestorEntidades entidades,
                         GestorTurismo turismo) throws IOException {
        int paquetesCargados = 0;
        String linea;
        int numero = 0;

        while ((linea = lector.readLine()) != null) {
            numero++;
            String limpia = linea.trim();
            if (limpia.isEmpty() || limpia.startsWith("#")) {
                continue;
            }
            try {
                String[] datos = limpia.split(";", -1);
                String tipo = datos[0].trim().toUpperCase(Locale.ROOT);
                if ("PAQUETE".equals(tipo)) {
                    cargarPaquete(datos, entidades, turismo);
                    paquetesCargados++;
                } else if ("ACTIVIDAD".equals(tipo)) {
                    cargarActividad(datos, turismo);
                } else {
                    throw new IllegalArgumentException("Tipo desconocido: " + datos[0]);
                }
            } catch (IllegalArgumentException ex) {
                System.err.println("Advertencia en paquetes, línea " + numero + ": " + ex.getMessage());
            }
        }
        return paquetesCargados;
    }

    private void cargarPaquete(String[] d, GestorEntidades entidades, GestorTurismo turismo) {
        validarCantidad(d, 12, "PAQUETE");
        GuiaTuristico guia = entidades.buscarPorIdentificador(d[8], GuiaTuristico.class);
        Vehiculo vehiculo = entidades.buscarPorIdentificador(d[9], Vehiculo.class);
        ColaboradorExterno proveedor = entidades.buscarPorIdentificador(d[10], ColaboradorExterno.class);

        if (guia == null) {
            throw new EntidadNoEncontradaException("No existe el guía " + d[8] + ".");
        }
        if (vehiculo == null) {
            throw new EntidadNoEncontradaException("No existe el vehículo " + d[9] + ".");
        }
        if (proveedor == null) {
            throw new EntidadNoEncontradaException("No existe el colaborador " + d[10] + ".");
        }

        PaqueteTuristico paquete = new PaqueteTuristico(
                d[1], d[2], d[3], d[4], convertirEntero(d[5], "duración"),
                convertirDouble(d[6], "precio"), convertirEntero(d[7], "cupo"),
                guia, vehiculo, proveedor, convertirBooleano(d[11])
        );
        turismo.agregarPaquete(paquete);
    }

    private void cargarActividad(String[] d, GestorTurismo turismo) {
        validarCantidad(d, 7, "ACTIVIDAD");
        PaqueteTuristico paquete = turismo.buscarPaquete(d[1]);
        if (paquete == null) {
            throw new EntidadNoEncontradaException("No existe el paquete " + d[1] + ".");
        }
        paquete.agregarActividad(new ActividadTuristica(
                d[2], d[3], LocalTime.parse(d[4]),
                convertirEntero(d[5], "duración de actividad"), d[6]
        ));
    }

    private int convertirEntero(String valor, String campo) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser entero.");
        }
    }

    private double convertirDouble(String valor, String campo) {
        try {
            return Double.parseDouble(valor.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser numérico.");
        }
    }

    private boolean convertirBooleano(String valor) {
        String limpio = valor.trim().toLowerCase(Locale.ROOT);
        if ("true".equals(limpio) || "si".equals(limpio) || "sí".equals(limpio) || "1".equals(limpio)) {
            return true;
        }
        if ("false".equals(limpio) || "no".equals(limpio) || "0".equals(limpio)) {
            return false;
        }
        throw new IllegalArgumentException("El estado activo debe ser true/false o sí/no.");
    }

    private void validarCantidad(String[] datos, int esperadas, String tipo) {
        if (datos.length != esperadas) {
            throw new IllegalArgumentException(
                    tipo + " debe tener " + esperadas + " columnas y contiene " + datos.length + "."
            );
        }
    }
}
