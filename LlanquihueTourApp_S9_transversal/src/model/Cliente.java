package model;

import util.Validador;

/**
 * Cliente que contrata una experiencia turística.
 */
public class Cliente extends Persona {

    private String preferenciaTour;
    private int cantidadViajerosHabitual;

    public Cliente() {
    }

    public Cliente(String rut, String nombre, String telefono, String correo, Direccion direccion,
                   String preferenciaTour, int cantidadViajerosHabitual) {
        super(rut, nombre, telefono, correo, direccion);
        setPreferenciaTour(preferenciaTour);
        setCantidadViajerosHabitual(cantidadViajerosHabitual);
    }

    public String getPreferenciaTour() {
        return preferenciaTour;
    }

    public void setPreferenciaTour(String preferenciaTour) {
        this.preferenciaTour = Validador.textoObligatorio(preferenciaTour, "La preferencia de tour");
    }

    public int getCantidadViajerosHabitual() {
        return cantidadViajerosHabitual;
    }

    public void setCantidadViajerosHabitual(int cantidadViajerosHabitual) {
        this.cantidadViajerosHabitual = Validador.enteroPositivo(
                cantidadViajerosHabitual,
                "La cantidad habitual de viajeros"
        );
    }

    /**
     * Alias conservado para compatibilidad con las etapas anteriores del proyecto.
     */
    public String getTipoTour() {
        return getPreferenciaTour();
    }

    /**
     * Alias conservado para compatibilidad con las etapas anteriores del proyecto.
     */
    public int getCantidadViajeros() {
        return getCantidadViajerosHabitual();
    }

    @Override
    public String mostrarResumen() {
        return "CLIENTE | " + resumenPersona()
                + " | Preferencia: " + preferenciaTour
                + " | Viajeros habituales: " + cantidadViajerosHabitual;
    }

    @Override
    public String toString() {
        return "CLIENTE"
                + "\n" + super.toString()
                + "\nPreferencia de tour: " + preferenciaTour
                + "\nCantidad habitual de viajeros: " + cantidadViajerosHabitual;
    }
}
