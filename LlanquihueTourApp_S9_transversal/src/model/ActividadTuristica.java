package model;

import util.Validador;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Actividad que forma parte del itinerario de un paquete turístico.
 */
public class ActividadTuristica {

    private String codigo;
    private String nombre;
    private LocalTime horaInicio;
    private int duracionMinutos;
    private String responsable;

    public ActividadTuristica(String codigo, String nombre, LocalTime horaInicio,
                              int duracionMinutos, String responsable) {
        setCodigo(codigo);
        setNombre(nombre);
        setHoraInicio(horaInicio);
        setDuracionMinutos(duracionMinutos);
        setResponsable(responsable);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = Validador.textoObligatorio(codigo, "El código de actividad").toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.textoObligatorio(nombre, "El nombre de actividad");
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        if (horaInicio == null) {
            throw new IllegalArgumentException("La hora de inicio es obligatoria.");
        }
        this.horaInicio = horaInicio;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = Validador.enteroPositivo(duracionMinutos, "La duración");
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = Validador.textoObligatorio(responsable, "El responsable");
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre
                + " | Inicio: " + horaInicio.format(DateTimeFormatter.ofPattern("HH:mm"))
                + " | Duración: " + duracionMinutos + " min"
                + " | Responsable: " + responsable;
    }
}
