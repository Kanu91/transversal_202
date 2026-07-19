package app;

import data.GestorEntidades;
import data.GestorTurismo;
import model.PaqueteTuristico;
import model.Registrable;
import model.Reserva;
import service.CargadorPaquetesTXT;
import service.CargadorReservasTXT;
import ui.LlanquihueTourGUI;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Punto de entrada del sistema Llanquihue Tour.
 */
public class Main {

    public static void main(String[] args) {
        GestorEntidades gestorEntidades = new GestorEntidades();
        GestorTurismo gestorTurismo = new GestorTurismo();

        cargarDatosIniciales(gestorEntidades, gestorTurismo);
        mostrarDemostracionConsola(gestorEntidades, gestorTurismo, args);

        if (usarSoloConsola(args) || GraphicsEnvironment.isHeadless()) {
            System.out.println("\nModo consola finalizado. La interfaz gráfica no será iniciada.");
            return;
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LlanquihueTourGUI(gestorEntidades, gestorTurismo).iniciar();
            }
        });
    }

    private static void cargarDatosIniciales(GestorEntidades entidades, GestorTurismo turismo) {
        cargarEntidades(entidades);
        cargarPaquetes(entidades, turismo);
        cargarReservas(entidades, turismo);
    }

    private static void cargarEntidades(GestorEntidades gestor) {
        Path ruta = Paths.get("resources", "entidades.csv");
        try {
            int cantidad;
            if (Files.exists(ruta)) {
                cantidad = gestor.cargarDesdeArchivo(ruta);
            } else {
                try (InputStream recurso = Main.class.getResourceAsStream("/entidades.csv")) {
                    cantidad = gestor.cargarDesdeRecurso(recurso);
                }
            }
            System.out.println("Entidades cargadas: " + cantidad);
        } catch (Exception ex) {
            System.err.println("No fue posible cargar entidades: " + ex.getMessage());
        }
    }

    private static void cargarPaquetes(GestorEntidades entidades, GestorTurismo turismo) {
        CargadorPaquetesTXT cargador = new CargadorPaquetesTXT();
        Path ruta = Paths.get("resources", "paquetes.txt");
        try {
            int cantidad;
            if (Files.exists(ruta)) {
                cantidad = cargador.cargar(ruta, entidades, turismo);
            } else {
                try (InputStream recurso = Main.class.getResourceAsStream("/paquetes.txt")) {
                    cantidad = cargador.cargar(recurso, entidades, turismo);
                }
            }
            System.out.println("Paquetes cargados: " + cantidad);
        } catch (Exception ex) {
            System.err.println("No fue posible cargar paquetes: " + ex.getMessage());
        }
    }

    private static void cargarReservas(GestorEntidades entidades, GestorTurismo turismo) {
        CargadorReservasTXT cargador = new CargadorReservasTXT();
        Path ruta = Paths.get("resources", "reservas.txt");
        try {
            int cantidad;
            if (Files.exists(ruta)) {
                cantidad = cargador.cargar(ruta, entidades, turismo);
            } else {
                try (InputStream recurso = Main.class.getResourceAsStream("/reservas.txt")) {
                    cantidad = cargador.cargar(recurso, entidades, turismo);
                }
            }
            System.out.println("Reservas cargadas: " + cantidad);
        } catch (Exception ex) {
            System.err.println("No fue posible cargar reservas: " + ex.getMessage());
        }
    }

    private static void mostrarDemostracionConsola(GestorEntidades entidades,
                                                     GestorTurismo turismo,
                                                     String[] args) {
        System.out.println("\n=== SISTEMA LLANQUIHUE TOUR ===");
        System.out.println("Entidades: " + entidades.cantidadEntidades());
        System.out.println("Paquetes: " + turismo.getPaquetes().size());
        System.out.println("Reservas: " + turismo.getReservas().size());
        System.out.println("\n=== PAQUETES DISPONIBLES ===");
        for (PaqueteTuristico paquete : turismo.getPaquetes()) {
            System.out.println(paquete.mostrarResumen());
        }
        System.out.println("\n=== RESERVAS ===");
        for (Reserva reserva : turismo.getReservas()) {
            System.out.println(reserva.mostrarResumen());
        }
        System.out.println("\n=== ESTADÍSTICAS ===");
        System.out.println(entidades.generarEstadisticas());
        System.out.println(turismo.generarEstadisticas());

        String textoBusqueda = obtenerArgumento(args, "--buscar=");
        if (textoBusqueda != null) {
            mostrarBusqueda(entidades, turismo, textoBusqueda);
        }
    }

    private static void mostrarBusqueda(GestorEntidades entidades,
                                        GestorTurismo turismo,
                                        String texto) {
        System.out.println("\n=== RESULTADOS PARA: " + texto + " ===");
        boolean encontrado = false;

        List<Registrable> resultadosEntidades = entidades.buscarPorTexto(texto);
        for (Registrable entidad : resultadosEntidades) {
            System.out.println(entidad.mostrarResumen());
            encontrado = true;
        }
        for (PaqueteTuristico paquete : turismo.buscarPaquetesPorTexto(texto)) {
            System.out.println(paquete.mostrarResumen());
            encontrado = true;
        }
        for (Reserva reserva : turismo.buscarReservasPorCliente(texto)) {
            System.out.println(reserva.mostrarResumen());
            encontrado = true;
        }

        if (!encontrado) {
            System.out.println("No se encontraron coincidencias.");
        }
    }

    private static String obtenerArgumento(String[] args, String prefijo) {
        for (String argumento : args) {
            if (argumento.startsWith(prefijo)) {
                return argumento.substring(prefijo.length()).trim();
            }
        }
        return null;
    }

    private static boolean usarSoloConsola(String[] args) {
        for (String argumento : args) {
            if ("--solo-consola".equalsIgnoreCase(argumento)) {
                return true;
            }
        }
        return false;
    }
}
