package data;

import model.Cliente;
import model.ColaboradorExterno;
import model.GuiaTuristico;
import model.Registrable;
import model.Vehiculo;
import service.CargadorEntidadesCSV;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Administra una colección polimórfica de entidades registrables.
 * Utiliza ArrayList para mantener el orden y HashMap para búsquedas rápidas.
 */
public class GestorEntidades {

    private final List<Registrable> entidades;
    private final Map<String, Registrable> indicePorIdentificador;
    private final CargadorEntidadesCSV cargadorCSV;

    public GestorEntidades() {
        entidades = new ArrayList<Registrable>();
        indicePorIdentificador = new HashMap<String, Registrable>();
        cargadorCSV = new CargadorEntidadesCSV();
    }

    public void agregarEntidad(Registrable entidad) {
        agregarEntidad(entidad, true);
    }

    /**
     * Sobrecarga que permite controlar la validación de duplicados.
     */
    public void agregarEntidad(Registrable entidad, boolean validarDuplicado) {
        if (entidad == null) {
            throw new IllegalArgumentException("La entidad no puede ser nula.");
        }

        String clave = normalizarIdentificador(entidad.getIdentificador());
        if (validarDuplicado && indicePorIdentificador.containsKey(clave)) {
            throw new IllegalArgumentException(
                    "Ya existe una entidad con el identificador " + entidad.getIdentificador() + "."
            );
        }

        entidades.add(entidad);
        indicePorIdentificador.put(clave, entidad);
    }

    public int cargarDesdeArchivo(Path rutaArchivo) throws IOException {
        return agregarSinDuplicados(cargadorCSV.cargar(rutaArchivo));
    }

    public int cargarDesdeRecurso(InputStream flujoEntrada) throws IOException {
        return agregarSinDuplicados(cargadorCSV.cargar(flujoEntrada));
    }

    private int agregarSinDuplicados(List<Registrable> nuevasEntidades) {
        int agregadas = 0;
        for (Registrable entidad : nuevasEntidades) {
            try {
                agregarEntidad(entidad);
                agregadas++;
            } catch (IllegalArgumentException ex) {
                System.err.println("Advertencia: " + ex.getMessage());
            }
        }
        return agregadas;
    }

    public Registrable buscarPorIdentificador(String identificador) {
        if (identificador == null || identificador.trim().isEmpty()) {
            return null;
        }
        return indicePorIdentificador.get(normalizarIdentificador(identificador));
    }

    /**
     * Búsqueda genérica por identificador y tipo esperado.
     */
    public <T extends Registrable> T buscarPorIdentificador(String identificador, Class<T> tipo) {
        Registrable encontrada = buscarPorIdentificador(identificador);
        if (encontrada == null || !tipo.isInstance(encontrada)) {
            return null;
        }
        return tipo.cast(encontrada);
    }

    public List<Registrable> buscarPorTexto(String texto) {
        List<Registrable> coincidencias = new ArrayList<Registrable>();
        if (texto == null || texto.trim().isEmpty()) {
            return coincidencias;
        }

        String textoBuscado = texto.trim().toLowerCase(Locale.ROOT);
        for (Registrable entidad : entidades) {
            if (entidad.mostrarDatos().toLowerCase(Locale.ROOT).contains(textoBuscado)) {
                coincidencias.add(entidad);
            }
        }
        return coincidencias;
    }

    public List<Registrable> getEntidades() {
        return Collections.unmodifiableList(entidades);
    }

    public List<Cliente> obtenerClientes() {
        return filtrarPorTipo(Cliente.class);
    }

    public List<GuiaTuristico> obtenerGuias() {
        return filtrarPorTipo(GuiaTuristico.class);
    }

    public List<ColaboradorExterno> obtenerColaboradores() {
        return filtrarPorTipo(ColaboradorExterno.class);
    }

    public List<Vehiculo> obtenerVehiculos() {
        return filtrarPorTipo(Vehiculo.class);
    }

    private <T extends Registrable> List<T> filtrarPorTipo(Class<T> tipo) {
        List<T> resultado = new ArrayList<T>();
        for (Registrable entidad : entidades) {
            if (tipo.isInstance(entidad)) {
                resultado.add(tipo.cast(entidad));
            }
        }
        return resultado;
    }

    public int cantidadEntidades() {
        return entidades.size();
    }

    /**
     * Usa instanceof para aplicar una lógica distinta según el tipo real
     * de cada objeto almacenado en List<Registrable>.
     */
    public String generarListadoDiferenciado() {
        if (entidades.isEmpty()) {
            return "No existen entidades registradas.";
        }

        StringBuilder salida = new StringBuilder();
        int numero = 1;
        for (Registrable entidad : entidades) {
            salida.append(numero).append(". ").append(entidad.mostrarResumen()).append('\n');

            if (entidad instanceof Cliente) {
                Cliente cliente = (Cliente) entidad;
                salida.append("   Acción sugerida: ofrecer experiencias de ")
                        .append(cliente.getPreferenciaTour()).append(".\n");
            } else if (entidad instanceof GuiaTuristico) {
                GuiaTuristico guia = (GuiaTuristico) entidad;
                salida.append("   Acción sugerida: asignar a una actividad de ")
                        .append(guia.getEspecialidad()).append(".\n");
            } else if (entidad instanceof ColaboradorExterno) {
                ColaboradorExterno colaborador = (ColaboradorExterno) entidad;
                salida.append("   Acción sugerida: confirmar servicio con ")
                        .append(colaborador.getEmpresa()).append(".\n");
            } else if (entidad instanceof Vehiculo) {
                Vehiculo vehiculo = (Vehiculo) entidad;
                salida.append("   Acción sugerida: ")
                        .append(vehiculo.isDisponible()
                                ? "vehículo disponible para asignación."
                                : "vehículo no disponible; revisar planificación.")
                        .append('\n');
            }
            salida.append("--------------------------------------------------\n");
            numero++;
        }
        return salida.toString();
    }

    public String generarEstadisticas() {
        int vehiculosDisponibles = 0;
        for (Vehiculo vehiculo : obtenerVehiculos()) {
            if (vehiculo.isDisponible()) {
                vehiculosDisponibles++;
            }
        }

        return "Total de entidades: " + entidades.size()
                + "\nClientes: " + obtenerClientes().size()
                + "\nGuías turísticos: " + obtenerGuias().size()
                + "\nColaboradores externos: " + obtenerColaboradores().size()
                + "\nVehículos: " + obtenerVehiculos().size()
                + "\nVehículos disponibles: " + vehiculosDisponibles;
    }

    private String normalizarIdentificador(String identificador) {
        return identificador.replace(".", "")
                .replace("-", "")
                .replace(" ", "")
                .toUpperCase(Locale.ROOT);
    }
}
