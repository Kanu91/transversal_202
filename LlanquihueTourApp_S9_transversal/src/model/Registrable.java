package model;

/**
 * Contrato común para las entidades administradas por Llanquihue Tour.
 * Permite almacenar distintos tipos de objetos en colecciones polimórficas.
 */
public interface Registrable {

    /**
     * Obtiene el identificador único de la entidad.
     *
     * @return RUT, patente, código de paquete o código de reserva
     */
    String getIdentificador();

    /**
     * Entrega una descripción breve y personalizada de la entidad.
     *
     * @return resumen legible de la entidad
     */
    String mostrarResumen();

    /**
     * Método reutilizable de la interfaz para mostrar el detalle completo.
     *
     * @return representación completa del objeto
     */
    default String mostrarDatos() {
        return toString();
    }
}
