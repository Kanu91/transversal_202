package service;

import model.Cliente;
import model.ColaboradorExterno;
import model.Direccion;
import model.GuiaTuristico;
import model.Registrable;
import model.Vehiculo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lee entidades desde un archivo CSV o TXT separado por punto y coma.
 */
public class CargadorEntidadesCSV {

    public List<Registrable> cargar(Path rutaArchivo) throws IOException {
        if (rutaArchivo == null || !Files.exists(rutaArchivo)) {
            throw new IOException("No se encontró el archivo: " + rutaArchivo);
        }
        try (BufferedReader lector = Files.newBufferedReader(rutaArchivo, StandardCharsets.UTF_8)) {
            return procesarLineas(lector);
        }
    }

    public List<Registrable> cargar(InputStream flujoEntrada) throws IOException {
        if (flujoEntrada == null) {
            throw new IOException("No fue posible acceder al recurso de entidades.");
        }
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(flujoEntrada, StandardCharsets.UTF_8))) {
            return procesarLineas(lector);
        }
    }

    private List<Registrable> procesarLineas(BufferedReader lector) throws IOException {
        List<Registrable> entidades = new ArrayList<Registrable>();
        String linea;
        int numeroLinea = 0;

        while ((linea = lector.readLine()) != null) {
            numeroLinea++;
            String limpia = linea.trim();
            if (limpia.isEmpty() || limpia.startsWith("#")) {
                continue;
            }
            try {
                entidades.add(convertirLinea(limpia));
            } catch (IllegalArgumentException ex) {
                System.err.println("Advertencia en entidades, línea " + numeroLinea + ": " + ex.getMessage());
            }
        }
        return entidades;
    }

    private Registrable convertirLinea(String linea) {
        String[] datos = linea.split(";", -1);
        String tipo = datos[0].trim().toUpperCase(Locale.ROOT);

        if ("CLIENTE".equals(tipo)) {
            validarCantidadColumnas(datos, 11, tipo);
            return new Cliente(datos[1], datos[2], datos[3], datos[4], crearDireccion(datos, 5),
                    datos[9], convertirEntero(datos[10], "cantidad de viajeros"));
        }
        if ("GUIA".equals(tipo) || "GUÍA".equals(tipo)) {
            validarCantidadColumnas(datos, 11, tipo);
            return new GuiaTuristico(datos[1], datos[2], datos[3], datos[4], crearDireccion(datos, 5),
                    datos[9], convertirEntero(datos[10], "años de experiencia"));
        }
        if ("COLABORADOR".equals(tipo) || "COLABORADOR_EXTERNO".equals(tipo)) {
            validarCantidadColumnas(datos, 11, tipo);
            return new ColaboradorExterno(datos[1], datos[2], datos[3], datos[4],
                    crearDireccion(datos, 5), datos[9], datos[10]);
        }
        if ("VEHICULO".equals(tipo) || "VEHÍCULO".equals(tipo)) {
            validarCantidadColumnas(datos, 8, tipo);
            return new Vehiculo(datos[1], datos[2], datos[3],
                    convertirEntero(datos[4], "año"),
                    convertirEntero(datos[5], "capacidad"), datos[6], convertirBooleano(datos[7]));
        }
        throw new IllegalArgumentException("Tipo de entidad desconocido: " + datos[0]);
    }

    private Direccion crearDireccion(String[] datos, int indice) {
        return new Direccion(datos[indice], datos[indice + 1], datos[indice + 2], datos[indice + 3]);
    }

    private int convertirEntero(String valor, String campo) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser un entero.");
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
        throw new IllegalArgumentException("El estado disponible debe ser true/false o sí/no.");
    }

    private void validarCantidadColumnas(String[] datos, int esperadas, String tipo) {
        if (datos.length != esperadas) {
            throw new IllegalArgumentException(
                    "La entidad " + tipo + " debe contener " + esperadas
                            + " columnas, pero contiene " + datos.length + "."
            );
        }
    }
}
