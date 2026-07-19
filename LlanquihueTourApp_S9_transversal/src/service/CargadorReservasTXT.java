package service;

import data.GestorEntidades;
import data.GestorTurismo;
import exception.EntidadNoEncontradaException;
import model.Cliente;
import model.EstadoReserva;
import model.PaqueteTuristico;
import model.Reserva;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Carga reservas desde un archivo TXT separado por punto y coma.
 */
public class CargadorReservasTXT {

    public int cargar(Path ruta, GestorEntidades entidades, GestorTurismo turismo) throws IOException {
        if (ruta == null || !Files.exists(ruta)) {
            throw new IOException("No se encontró el archivo de reservas: " + ruta);
        }
        try (BufferedReader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            return procesar(lector, entidades, turismo);
        }
    }

    public int cargar(InputStream flujo, GestorEntidades entidades, GestorTurismo turismo) throws IOException {
        if (flujo == null) {
            throw new IOException("No fue posible acceder al recurso de reservas.");
        }
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(flujo, StandardCharsets.UTF_8))) {
            return procesar(lector, entidades, turismo);
        }
    }

    private int procesar(BufferedReader lector, GestorEntidades entidades,
                         GestorTurismo turismo) throws IOException {
        int cargadas = 0;
        String linea;
        int numero = 0;
        while ((linea = lector.readLine()) != null) {
            numero++;
            String limpia = linea.trim();
            if (limpia.isEmpty() || limpia.startsWith("#")) {
                continue;
            }
            try {
                String[] d = limpia.split(";", -1);
                if (d.length != 8 || !"RESERVA".equalsIgnoreCase(d[0])) {
                    throw new IllegalArgumentException("Formato de reserva inválido.");
                }

                Cliente cliente = entidades.buscarPorIdentificador(d[2], Cliente.class);
                PaqueteTuristico paquete = turismo.buscarPaquete(d[3]);
                if (cliente == null) {
                    throw new EntidadNoEncontradaException("No existe el cliente " + d[2] + ".");
                }
                if (paquete == null) {
                    throw new EntidadNoEncontradaException("No existe el paquete " + d[3] + ".");
                }

                Reserva reserva = new Reserva(
                        d[1], cliente, paquete, LocalDate.parse(d[4]),
                        Integer.parseInt(d[5]), EstadoReserva.valueOf(d[6].toUpperCase()),
                        LocalDateTime.parse(d[7])
                );
                turismo.agregarReserva(reserva);
                cargadas++;
            } catch (RuntimeException ex) {
                System.err.println("Advertencia en reservas, línea " + numero + ": " + ex.getMessage());
            }
        }
        return cargadas;
    }
}
