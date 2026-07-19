package model;

import util.Validador;

/**
 * Recurso de transporte utilizado para realizar los servicios turísticos.
 */
public class Vehiculo implements Registrable {

    private String patente;
    private String marca;
    private String modelo;
    private int anio;
    private int capacidadPasajeros;
    private String tipoVehiculo;
    private boolean disponible;

    public Vehiculo() {
    }

    public Vehiculo(String patente, String marca, String modelo, int anio,
                    int capacidadPasajeros, String tipoVehiculo, boolean disponible) {
        setPatente(patente);
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
        setCapacidadPasajeros(capacidadPasajeros);
        setTipoVehiculo(tipoVehiculo);
        setDisponible(disponible);
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        this.patente = Validador.textoObligatorio(patente, "La patente")
                .replace("-", "")
                .replace(" ", "")
                .toUpperCase();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = Validador.textoObligatorio(marca, "La marca");
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = Validador.textoObligatorio(modelo, "El modelo");
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = Validador.validarAnioVehiculo(anio);
    }

    public int getCapacidadPasajeros() {
        return capacidadPasajeros;
    }

    public void setCapacidadPasajeros(int capacidadPasajeros) {
        this.capacidadPasajeros = Validador.enteroPositivo(
                capacidadPasajeros,
                "La capacidad de pasajeros"
        );
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(String tipoVehiculo) {
        this.tipoVehiculo = Validador.textoObligatorio(tipoVehiculo, "El tipo de vehículo");
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    @Override
    public String getIdentificador() {
        return patente;
    }

    @Override
    public String mostrarResumen() {
        return "VEHÍCULO | Patente: " + patente
                + " | " + marca + " " + modelo
                + " | Tipo: " + tipoVehiculo
                + " | Capacidad: " + capacidadPasajeros
                + " | Estado: " + (disponible ? "Disponible" : "No disponible");
    }

    @Override
    public String toString() {
        return "VEHÍCULO"
                + "\nPatente: " + patente
                + "\nMarca: " + marca
                + "\nModelo: " + modelo
                + "\nAño: " + anio
                + "\nCapacidad de pasajeros: " + capacidadPasajeros
                + "\nTipo de vehículo: " + tipoVehiculo
                + "\nDisponible: " + (disponible ? "Sí" : "No");
    }
}
