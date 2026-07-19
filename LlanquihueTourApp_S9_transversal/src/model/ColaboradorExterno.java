package model;

import util.Validador;

/**
 * Persona externa que presta servicios de transporte, alojamiento u otros
 * servicios requeridos por la agencia.
 */
public class ColaboradorExterno extends Persona {

    private String empresa;
    private String servicioPrestado;

    public ColaboradorExterno() {
    }

    public ColaboradorExterno(String rut, String nombre, String telefono, String correo,
                              Direccion direccion, String empresa, String servicioPrestado) {
        super(rut, nombre, telefono, correo, direccion);
        setEmpresa(empresa);
        setServicioPrestado(servicioPrestado);
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = Validador.textoObligatorio(empresa, "La empresa");
    }

    public String getServicioPrestado() {
        return servicioPrestado;
    }

    public void setServicioPrestado(String servicioPrestado) {
        this.servicioPrestado = Validador.textoObligatorio(
                servicioPrestado,
                "El servicio prestado"
        );
    }

    @Override
    public String mostrarResumen() {
        return "COLABORADOR EXTERNO | " + resumenPersona()
                + " | Empresa: " + empresa
                + " | Servicio: " + servicioPrestado;
    }

    @Override
    public String toString() {
        return "COLABORADOR EXTERNO"
                + "\n" + super.toString()
                + "\nEmpresa: " + empresa
                + "\nServicio prestado: " + servicioPrestado;
    }
}
