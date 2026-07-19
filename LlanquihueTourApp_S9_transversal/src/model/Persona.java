package model;

import util.Validador;

/**
 * Superclase abstracta que concentra los datos comunes de las personas
 * vinculadas con la agencia.
 */
public abstract class Persona implements Registrable {

    private String rut;
    private String nombre;
    private String telefono;
    private String correo;
    private Direccion direccion;

    public Persona() {
    }

    public Persona(String rut, String nombre, String telefono, String correo, Direccion direccion) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
        setDireccion(direccion);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = Validador.validarRut(rut);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.textoObligatorio(nombre, "El nombre");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validador.textoObligatorio(telefono, "El teléfono");
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = Validador.validarCorreo(correo);
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        if (direccion == null) {
            throw new IllegalArgumentException("La dirección es obligatoria.");
        }
        this.direccion = direccion;
    }

    @Override
    public String getIdentificador() {
        return rut;
    }

    protected String resumenPersona() {
        return nombre + " | RUT: " + rut + " | Comuna: " + direccion.getComuna();
    }

    @Override
    public String toString() {
        return "RUT: " + rut
                + "\nNombre: " + nombre
                + "\nTeléfono: " + telefono
                + "\nCorreo: " + correo
                + "\nDirección: " + direccion;
    }
}
