package model;

import util.Validador;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Reserva que relaciona mediante composición a un cliente con un paquete turístico.
 */
public class Reserva implements Registrable {

    private String codigo;
    private Cliente cliente;
    private PaqueteTuristico paquete;
    private LocalDate fechaTour;
    private int cantidadPasajeros;
    private EstadoReserva estado;
    private LocalDateTime fechaRegistro;

    public Reserva(String codigo, Cliente cliente, PaqueteTuristico paquete,
                   LocalDate fechaTour, int cantidadPasajeros) {
        this(codigo, cliente, paquete, fechaTour, cantidadPasajeros,
                EstadoReserva.CONFIRMADA, LocalDateTime.now());
    }

    public Reserva(String codigo, Cliente cliente, PaqueteTuristico paquete,
                   LocalDate fechaTour, int cantidadPasajeros,
                   EstadoReserva estado, LocalDateTime fechaRegistro) {
        setCodigo(codigo);
        setCliente(cliente);
        setPaquete(paquete);
        setFechaTour(fechaTour);
        setCantidadPasajeros(cantidadPasajeros);
        setEstado(estado);
        setFechaRegistro(fechaRegistro);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = Validador.textoObligatorio(codigo, "El código de reserva").toUpperCase();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        this.cliente = cliente;
    }

    public PaqueteTuristico getPaquete() {
        return paquete;
    }

    public void setPaquete(PaqueteTuristico paquete) {
        if (paquete == null) {
            throw new IllegalArgumentException("El paquete turístico es obligatorio.");
        }
        this.paquete = paquete;
    }

    public LocalDate getFechaTour() {
        return fechaTour;
    }

    public void setFechaTour(LocalDate fechaTour) {
        if (fechaTour == null) {
            throw new IllegalArgumentException("La fecha del tour es obligatoria.");
        }
        this.fechaTour = fechaTour;
    }

    public int getCantidadPasajeros() {
        return cantidadPasajeros;
    }

    public void setCantidadPasajeros(int cantidadPasajeros) {
        this.cantidadPasajeros = Validador.enteroPositivo(
                cantidadPasajeros,
                "La cantidad de pasajeros"
        );
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la reserva es obligatorio.");
        }
        this.estado = estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        if (fechaRegistro == null) {
            throw new IllegalArgumentException("La fecha de registro es obligatoria.");
        }
        this.fechaRegistro = fechaRegistro;
    }

    public double calcularTotal() {
        return paquete.getPrecioPorPersona() * cantidadPasajeros;
    }

    public void cancelar() {
        estado = EstadoReserva.CANCELADA;
    }

    @Override
    public String getIdentificador() {
        return codigo;
    }

    @Override
    public String mostrarResumen() {
        return "RESERVA | " + codigo
                + " | Cliente: " + cliente.getNombre()
                + " | Paquete: " + paquete.getCodigo() + " - " + paquete.getNombre()
                + " | Fecha: " + fechaTour.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                + " | Pasajeros: " + cantidadPasajeros
                + " | Total: $" + String.format("%,.0f", calcularTotal())
                + " | Estado: " + estado;
    }

    @Override
    public String toString() {
        return mostrarResumen()
                + "\nRUT cliente: " + cliente.getRut()
                + "\nFecha de registro: "
                + fechaRegistro.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
}
