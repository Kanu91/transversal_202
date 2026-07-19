package model;

import util.Validador;

/**
 * Guía encargado de acompañar y orientar a los turistas.
 */
public class GuiaTuristico extends Persona {

    private String especialidad;
    private int aniosExperiencia;

    public GuiaTuristico() {
    }

    public GuiaTuristico(String rut, String nombre, String telefono, String correo,
                         Direccion direccion, String especialidad, int aniosExperiencia) {
        super(rut, nombre, telefono, correo, direccion);
        setEspecialidad(especialidad);
        setAniosExperiencia(aniosExperiencia);
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = Validador.textoObligatorio(especialidad, "La especialidad");
    }

    public int getAniosExperiencia() {
        return aniosExperiencia;
    }

    public void setAniosExperiencia(int aniosExperiencia) {
        this.aniosExperiencia = Validador.enteroNoNegativo(
                aniosExperiencia,
                "Los años de experiencia"
        );
    }

    @Override
    public String mostrarResumen() {
        return "GUÍA TURÍSTICO | " + resumenPersona()
                + " | Especialidad: " + especialidad
                + " | Experiencia: " + aniosExperiencia + " años";
    }

    @Override
    public String toString() {
        return "GUÍA TURÍSTICO"
                + "\n" + super.toString()
                + "\nEspecialidad: " + especialidad
                + "\nAños de experiencia: " + aniosExperiencia;
    }
}
