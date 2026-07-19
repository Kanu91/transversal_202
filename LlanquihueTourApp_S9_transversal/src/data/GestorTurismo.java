package data;

import exception.CupoInsuficienteException;
import exception.EntidadNoEncontradaException;
import model.Cliente;
import model.EstadoReserva;
import model.PaqueteTuristico;
import model.Reserva;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Gestiona paquetes, reservas, cupos e historial de operaciones.
 */
public class GestorTurismo {

    private final List<PaqueteTuristico> paquetes;
    private final Map<String, PaqueteTuristico> paquetesPorCodigo;
    private final List<Reserva> reservas;
    private final Map<String, Reserva> reservasPorCodigo;
    private final Deque<String> historialOperaciones;
    private int secuenciaReserva;

    public GestorTurismo() {
        paquetes = new ArrayList<PaqueteTuristico>();
        paquetesPorCodigo = new HashMap<String, PaqueteTuristico>();
        reservas = new ArrayList<Reserva>();
        reservasPorCodigo = new HashMap<String, Reserva>();
        historialOperaciones = new ArrayDeque<String>();
        secuenciaReserva = 1;
    }

    public void agregarPaquete(PaqueteTuristico paquete) {
        if (paquete == null) {
            throw new IllegalArgumentException("El paquete no puede ser nulo.");
        }
        String clave = normalizar(paquete.getCodigo());
        if (paquetesPorCodigo.containsKey(clave)) {
            throw new IllegalArgumentException("Ya existe el paquete " + paquete.getCodigo() + ".");
        }
        paquetes.add(paquete);
        paquetesPorCodigo.put(clave, paquete);
        registrarOperacion("Paquete registrado: " + paquete.getCodigo());
    }

    public PaqueteTuristico buscarPaquete(String codigo) {
        if (codigo == null) {
            return null;
        }
        return paquetesPorCodigo.get(normalizar(codigo));
    }

    public Reserva buscarReserva(String codigo) {
        if (codigo == null) {
            return null;
        }
        return reservasPorCodigo.get(normalizar(codigo));
    }

    public Reserva crearReserva(Cliente cliente, PaqueteTuristico paquete,
                                LocalDate fechaTour, int pasajeros) {
        String codigo = obtenerSiguienteCodigoReserva();
        Reserva reserva = new Reserva(codigo, cliente, paquete, fechaTour, pasajeros);
        agregarReserva(reserva);
        return reserva;
    }

    public void agregarReserva(Reserva reserva) {
        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no puede ser nula.");
        }

        String clave = normalizar(reserva.getCodigo());
        if (reservasPorCodigo.containsKey(clave)) {
            throw new IllegalArgumentException("Ya existe la reserva " + reserva.getCodigo() + ".");
        }
        if (!reserva.getPaquete().isActivo()) {
            throw new IllegalArgumentException("El paquete seleccionado está inactivo.");
        }
        if (reserva.getFechaTour().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha del tour no puede estar en el pasado.");
        }

        int cuposDisponibles = calcularCuposDisponibles(
                reserva.getPaquete(),
                reserva.getFechaTour()
        );
        if (reserva.getEstado() == EstadoReserva.CONFIRMADA
                && reserva.getCantidadPasajeros() > cuposDisponibles) {
            throw new CupoInsuficienteException(
                    "No hay cupos suficientes. Disponibles: " + cuposDisponibles + "."
            );
        }

        reservas.add(reserva);
        reservasPorCodigo.put(clave, reserva);
        actualizarSecuencia(reserva.getCodigo());
        registrarOperacion("Reserva registrada: " + reserva.getCodigo());
    }

    public int calcularCuposDisponibles(PaqueteTuristico paquete, LocalDate fechaTour) {
        int ocupados = 0;
        for (Reserva reserva : reservas) {
            if (reserva.getEstado() == EstadoReserva.CONFIRMADA
                    && reserva.getPaquete().getCodigo().equalsIgnoreCase(paquete.getCodigo())
                    && reserva.getFechaTour().equals(fechaTour)) {
                ocupados += reserva.getCantidadPasajeros();
            }
        }
        return Math.max(0, paquete.getCupoMaximo() - ocupados);
    }

    public void cancelarReserva(String codigo) {
        Reserva reserva = buscarReserva(codigo);
        if (reserva == null) {
            throw new EntidadNoEncontradaException("No existe la reserva " + codigo + ".");
        }
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new IllegalArgumentException("La reserva ya se encuentra cancelada.");
        }
        reserva.cancelar();
        registrarOperacion("Reserva cancelada: " + reserva.getCodigo());
    }

    public List<PaqueteTuristico> getPaquetes() {
        return Collections.unmodifiableList(paquetes);
    }

    public List<Reserva> getReservas() {
        return Collections.unmodifiableList(reservas);
    }

    public List<PaqueteTuristico> buscarPaquetesPorTexto(String texto) {
        List<PaqueteTuristico> resultado = new ArrayList<PaqueteTuristico>();
        if (texto == null || texto.trim().isEmpty()) {
            return resultado;
        }
        String buscado = texto.toLowerCase(Locale.ROOT);
        for (PaqueteTuristico paquete : paquetes) {
            if (paquete.toString().toLowerCase(Locale.ROOT).contains(buscado)) {
                resultado.add(paquete);
            }
        }
        return resultado;
    }

    public List<Reserva> buscarReservasPorCliente(String rutONombre) {
        List<Reserva> resultado = new ArrayList<Reserva>();
        if (rutONombre == null || rutONombre.trim().isEmpty()) {
            return resultado;
        }
        String buscado = normalizar(rutONombre);
        for (Reserva reserva : reservas) {
            String rut = normalizar(reserva.getCliente().getRut());
            String nombre = normalizar(reserva.getCliente().getNombre());
            if (rut.contains(buscado) || nombre.contains(buscado)) {
                resultado.add(reserva);
            }
        }
        return resultado;
    }

    public String generarListadoPaquetes() {
        if (paquetes.isEmpty()) {
            return "No existen paquetes turísticos registrados.";
        }
        StringBuilder salida = new StringBuilder();
        for (PaqueteTuristico paquete : paquetes) {
            salida.append(paquete).append("\n--------------------------------------------------\n");
        }
        return salida.toString();
    }

    public String generarListadoReservas() {
        if (reservas.isEmpty()) {
            return "No existen reservas registradas.";
        }
        StringBuilder salida = new StringBuilder();
        for (Reserva reserva : reservas) {
            salida.append(reserva.mostrarResumen())
                    .append("\n--------------------------------------------------\n");
        }
        return salida.toString();
    }

    public String generarEstadisticas() {
        int confirmadas = 0;
        int canceladas = 0;
        double ventasConfirmadas = 0;
        for (Reserva reserva : reservas) {
            if (reserva.getEstado() == EstadoReserva.CONFIRMADA) {
                confirmadas++;
                ventasConfirmadas += reserva.calcularTotal();
            } else {
                canceladas++;
            }
        }

        return "Paquetes turísticos: " + paquetes.size()
                + "\nReservas totales: " + reservas.size()
                + "\nReservas confirmadas: " + confirmadas
                + "\nReservas canceladas: " + canceladas
                + "\nVentas confirmadas: $" + String.format("%,.0f", ventasConfirmadas);
    }

    public String mostrarHistorial() {
        if (historialOperaciones.isEmpty()) {
            return "No existen operaciones registradas.";
        }
        StringBuilder salida = new StringBuilder("Últimas operaciones (más reciente primero):\n");
        for (String operacion : historialOperaciones) {
            salida.append("• ").append(operacion).append('\n');
        }
        return salida.toString();
    }

    private void registrarOperacion(String descripcion) {
        historialOperaciones.push(LocalDateTime.now() + " | " + descripcion);
        while (historialOperaciones.size() > 20) {
            historialOperaciones.removeLast();
        }
    }

    private String obtenerSiguienteCodigoReserva() {
        int candidato = secuenciaReserva;
        String codigo;
        do {
            codigo = String.format("RES-%03d", candidato++);
        } while (reservasPorCodigo.containsKey(normalizar(codigo)));
        return codigo;
    }

    private void actualizarSecuencia(String codigo) {
        String numeros = codigo.replaceAll("[^0-9]", "");
        if (!numeros.isEmpty()) {
            try {
                int valor = Integer.parseInt(numeros);
                secuenciaReserva = Math.max(secuenciaReserva, valor + 1);
            } catch (NumberFormatException ignored) {
                // Se conserva la secuencia actual si el código no cabe en un entero.
            }
        }
    }

    private String normalizar(String valor) {
        return valor.replace(".", "")
                .replace("-", "")
                .replace(" ", "")
                .toUpperCase(Locale.ROOT);
    }
}
