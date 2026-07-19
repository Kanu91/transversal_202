package model;

import util.Validador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Paquete turístico compuesto por actividades, guía, vehículo y proveedor.
 */
public class PaqueteTuristico implements Registrable {

    private String codigo;
    private String nombre;
    private String descripcion;
    private String destino;
    private int duracionHoras;
    private double precioPorPersona;
    private int cupoMaximo;
    private GuiaTuristico guia;
    private Vehiculo vehiculo;
    private ColaboradorExterno proveedor;
    private boolean activo;
    private final List<ActividadTuristica> actividades;

    public PaqueteTuristico(String codigo, String nombre, String descripcion, String destino,
                            int duracionHoras, double precioPorPersona, int cupoMaximo,
                            GuiaTuristico guia, Vehiculo vehiculo,
                            ColaboradorExterno proveedor, boolean activo) {
        actividades = new ArrayList<ActividadTuristica>();
        setCodigo(codigo);
        setNombre(nombre);
        setDescripcion(descripcion);
        setDestino(destino);
        setDuracionHoras(duracionHoras);
        setPrecioPorPersona(precioPorPersona);
        setCupoMaximo(cupoMaximo);
        setGuia(guia);
        setVehiculo(vehiculo);
        setProveedor(proveedor);
        setActivo(activo);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = Validador.textoObligatorio(codigo, "El código del paquete").toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.textoObligatorio(nombre, "El nombre del paquete");
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = Validador.textoObligatorio(descripcion, "La descripción");
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = Validador.textoObligatorio(destino, "El destino");
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(int duracionHoras) {
        this.duracionHoras = Validador.enteroPositivo(duracionHoras, "La duración del paquete");
    }

    public double getPrecioPorPersona() {
        return precioPorPersona;
    }

    public void setPrecioPorPersona(double precioPorPersona) {
        this.precioPorPersona = Validador.decimalPositivo(precioPorPersona, "El precio por persona");
    }

    public int getCupoMaximo() {
        return cupoMaximo;
    }

    public void setCupoMaximo(int cupoMaximo) {
        this.cupoMaximo = Validador.enteroPositivo(cupoMaximo, "El cupo máximo");
    }

    public GuiaTuristico getGuia() {
        return guia;
    }

    public void setGuia(GuiaTuristico guia) {
        if (guia == null) {
            throw new IllegalArgumentException("El guía turístico es obligatorio.");
        }
        this.guia = guia;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public void setVehiculo(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo es obligatorio.");
        }
        this.vehiculo = vehiculo;
    }

    public ColaboradorExterno getProveedor() {
        return proveedor;
    }

    public void setProveedor(ColaboradorExterno proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor o colaborador es obligatorio.");
        }
        this.proveedor = proveedor;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void agregarActividad(ActividadTuristica actividad) {
        if (actividad == null) {
            throw new IllegalArgumentException("La actividad no puede ser nula.");
        }
        for (ActividadTuristica existente : actividades) {
            if (existente.getCodigo().equalsIgnoreCase(actividad.getCodigo())) {
                throw new IllegalArgumentException(
                        "Ya existe una actividad con código " + actividad.getCodigo() + "."
                );
            }
        }
        actividades.add(actividad);
    }

    public List<ActividadTuristica> getActividades() {
        return Collections.unmodifiableList(actividades);
    }

    @Override
    public String getIdentificador() {
        return codigo;
    }

    @Override
    public String mostrarResumen() {
        return "PAQUETE | " + codigo + " - " + nombre
                + " | Destino: " + destino
                + " | Duración: " + duracionHoras + " h"
                + " | Precio p/p: $" + String.format("%,.0f", precioPorPersona)
                + " | Cupo: " + cupoMaximo
                + " | Estado: " + (activo ? "Activo" : "Inactivo");
    }

    @Override
    public String toString() {
        StringBuilder salida = new StringBuilder();
        salida.append(mostrarResumen())
                .append("\nDescripción: ").append(descripcion)
                .append("\nGuía: ").append(guia.getNombre())
                .append("\nVehículo: ").append(vehiculo.getPatente())
                .append(" - ").append(vehiculo.getMarca()).append(' ').append(vehiculo.getModelo())
                .append("\nProveedor: ").append(proveedor.getEmpresa())
                .append(" - ").append(proveedor.getServicioPrestado())
                .append("\nItinerario:");

        if (actividades.isEmpty()) {
            salida.append(" sin actividades registradas");
        } else {
            for (ActividadTuristica actividad : actividades) {
                salida.append("\n  • ").append(actividad);
            }
        }
        return salida.toString();
    }
}
