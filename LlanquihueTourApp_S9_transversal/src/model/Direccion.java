package model;

import util.Validador;

/**
 * Clase utilizada mediante composición por las distintas personas.
 */
public class Direccion {

    private String calle;
    private String numero;
    private String comuna;
    private String region;

    public Direccion() {
    }

    public Direccion(String calle, String numero, String comuna, String region) {
        setCalle(calle);
        setNumero(numero);
        setComuna(comuna);
        setRegion(region);
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = Validador.textoObligatorio(calle, "La calle");
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = Validador.textoObligatorio(numero, "El número");
    }

    public String getComuna() {
        return comuna;
    }

    public void setComuna(String comuna) {
        this.comuna = Validador.textoObligatorio(comuna, "La comuna");
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = Validador.textoObligatorio(region, "La región");
    }

    @Override
    public String toString() {
        return calle + " " + numero + ", " + comuna + ", " + region;
    }
}
