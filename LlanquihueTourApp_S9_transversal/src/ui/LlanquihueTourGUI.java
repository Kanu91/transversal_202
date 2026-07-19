package ui;

import data.GestorEntidades;
import data.GestorTurismo;
import exception.EntidadNoEncontradaException;
import model.ActividadTuristica;
import model.Cliente;
import model.ColaboradorExterno;
import model.Direccion;
import model.GuiaTuristico;
import model.PaqueteTuristico;
import model.Registrable;
import model.Reserva;
import model.Vehiculo;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Interfaz gráfica del prototipo, implementada con componentes Swing.
 */
public class LlanquihueTourGUI {

    private static final int COLUMNAS_MENU_PRINCIPAL = 2;
    private static final int COLUMNAS_SUBMENU = 2;

    private final GestorEntidades gestorEntidades;
    private final GestorTurismo gestorTurismo;

    public LlanquihueTourGUI(GestorEntidades gestorEntidades, GestorTurismo gestorTurismo) {
        this.gestorEntidades = gestorEntidades;
        this.gestorTurismo = gestorTurismo;
    }

    public void iniciar() {
        boolean continuar = true;
        while (continuar) {
            String[] opciones = {
                    "Registrar persona o recurso",
                    "Registrar paquete",
                    "Crear reserva",
                    "Consultar registros",
                    "Buscar",
                    "Cancelar reserva",
                    "Cargar entidades desde archivo",
                    "Estadísticas",
                    "Historial",
                    "Salir"
            };

            int opcion = mostrarMenuEnColumnas(
                    "Llanquihue Tour - Evaluación Final",
                    "Seleccione una operación:",
                    opciones,
                    COLUMNAS_MENU_PRINCIPAL
            );

            try {
                switch (opcion) {
                    case 0:
                        registrarPersonaORecurso();
                        break;
                    case 1:
                        registrarPaquete();
                        break;
                    case 2:
                        crearReserva();
                        break;
                    case 3:
                        consultarRegistros();
                        break;
                    case 4:
                        buscarGlobal();
                        break;
                    case 5:
                        cancelarReserva();
                        break;
                    case 6:
                        cargarEntidades();
                        break;
                    case 7:
                        mostrarEstadisticas();
                        break;
                    case 8:
                        mostrarTexto("Historial de operaciones", gestorTurismo.mostrarHistorial());
                        break;
                    default:
                        continuar = false;
                        break;
                }
            } catch (OperacionCanceladaException ex) {
                // El usuario canceló el formulario y vuelve al menú.
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        JOptionPane.showMessageDialog(
                null,
                "Sistema finalizado.",
                "Llanquihue Tour",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void registrarPersonaORecurso() {
        String[] opciones = {"Cliente", "Guía turístico", "Colaborador externo", "Vehículo", "Volver"};
        int opcion = mostrarMenuEnColumnas(
                "Personas y recursos",
                "Seleccione el tipo de registro:",
                opciones,
                COLUMNAS_SUBMENU
        );

        switch (opcion) {
            case 0:
                registrarCliente();
                break;
            case 1:
                registrarGuia();
                break;
            case 2:
                registrarColaborador();
                break;
            case 3:
                registrarVehiculo();
                break;
            default:
                break;
        }
    }

    private void registrarCliente() {
        DatosPersona datos = solicitarDatosPersona("Registro de cliente");
        String preferencia = pedirTexto("Preferencia de tour:", "Registro de cliente");
        int viajeros = pedirEnteroPositivo("Cantidad habitual de viajeros:", "Registro de cliente");

        Cliente cliente = new Cliente(
                datos.rut, datos.nombre, datos.telefono, datos.correo, datos.direccion,
                preferencia, viajeros
        );
        gestorEntidades.agregarEntidad(cliente);
        mostrarRegistroExitoso(cliente);
    }

    private void registrarGuia() {
        DatosPersona datos = solicitarDatosPersona("Registro de guía turístico");
        String especialidad = pedirTexto("Especialidad:", "Registro de guía turístico");
        int experiencia = pedirEnteroNoNegativo("Años de experiencia:", "Registro de guía turístico");

        GuiaTuristico guia = new GuiaTuristico(
                datos.rut, datos.nombre, datos.telefono, datos.correo, datos.direccion,
                especialidad, experiencia
        );
        gestorEntidades.agregarEntidad(guia);
        mostrarRegistroExitoso(guia);
    }

    private void registrarColaborador() {
        DatosPersona datos = solicitarDatosPersona("Registro de colaborador externo");
        String empresa = pedirTexto("Empresa:", "Registro de colaborador externo");
        String servicio = pedirTexto("Servicio prestado:", "Registro de colaborador externo");

        ColaboradorExterno colaborador = new ColaboradorExterno(
                datos.rut, datos.nombre, datos.telefono, datos.correo, datos.direccion,
                empresa, servicio
        );
        gestorEntidades.agregarEntidad(colaborador);
        mostrarRegistroExitoso(colaborador);
    }

    private void registrarVehiculo() {
        String titulo = "Registro de vehículo";
        String patente = pedirTexto("Patente:", titulo);
        String marca = pedirTexto("Marca:", titulo);
        String modelo = pedirTexto("Modelo:", titulo);
        int anio = pedirEnteroPositivo("Año:", titulo);
        int capacidad = pedirEnteroPositivo("Capacidad de pasajeros:", titulo);
        String tipo = pedirTexto("Tipo de vehículo:", titulo);
        boolean disponible = pedirConfirmacion("¿El vehículo está disponible?", titulo);

        Vehiculo vehiculo = new Vehiculo(patente, marca, modelo, anio, capacidad, tipo, disponible);
        gestorEntidades.agregarEntidad(vehiculo);
        mostrarRegistroExitoso(vehiculo);
    }

    private void registrarPaquete() {
        String titulo = "Registro de paquete turístico";
        String codigo = pedirTexto("Código del paquete:", titulo);
        String nombre = pedirTexto("Nombre del paquete:", titulo);
        String descripcion = pedirTexto("Descripción:", titulo);
        String destino = pedirTexto("Destino:", titulo);
        int duracion = pedirEnteroPositivo("Duración total en horas:", titulo);
        double precio = pedirDoublePositivo("Precio por persona:", titulo);
        int cupo = pedirEnteroPositivo("Cupo máximo:", titulo);

        GuiaTuristico guia = buscarObligatorio(
                pedirTexto("RUT del guía asignado:", titulo),
                GuiaTuristico.class,
                "guía turístico"
        );
        Vehiculo vehiculo = buscarObligatorio(
                pedirTexto("Patente del vehículo:", titulo),
                Vehiculo.class,
                "vehículo"
        );
        ColaboradorExterno proveedor = buscarObligatorio(
                pedirTexto("RUT del colaborador o proveedor:", titulo),
                ColaboradorExterno.class,
                "colaborador externo"
        );

        PaqueteTuristico paquete = new PaqueteTuristico(
                codigo, nombre, descripcion, destino, duracion, precio, cupo,
                guia, vehiculo, proveedor, true
        );

        do {
            paquete.agregarActividad(solicitarActividad(titulo));
        } while (pedirConfirmacion("¿Desea agregar otra actividad al itinerario?", titulo));

        gestorTurismo.agregarPaquete(paquete);
        mostrarRegistroExitoso(paquete);
    }

    private ActividadTuristica solicitarActividad(String titulo) {
        String codigo = pedirTexto("Código de actividad:", titulo);
        String nombre = pedirTexto("Nombre de actividad:", titulo);
        LocalTime hora = pedirHora("Hora de inicio (HH:mm):", titulo);
        int duracion = pedirEnteroPositivo("Duración en minutos:", titulo);
        String responsable = pedirTexto("Responsable:", titulo);
        return new ActividadTuristica(codigo, nombre, hora, duracion, responsable);
    }

    private void crearReserva() {
        String titulo = "Crear reserva";
        Cliente cliente = buscarObligatorio(
                pedirTexto("RUT del cliente:", titulo),
                Cliente.class,
                "cliente"
        );
        String codigoPaquete = pedirTexto("Código del paquete:", titulo);
        PaqueteTuristico paquete = gestorTurismo.buscarPaquete(codigoPaquete);
        if (paquete == null) {
            throw new EntidadNoEncontradaException("No existe el paquete " + codigoPaquete + ".");
        }

        LocalDate fecha = pedirFecha("Fecha del tour (AAAA-MM-DD):", titulo);
        int pasajeros = pedirEnteroPositivo("Cantidad de pasajeros:", titulo);
        Reserva reserva = gestorTurismo.crearReserva(cliente, paquete, fecha, pasajeros);
        mostrarRegistroExitoso(reserva);
    }

    private void consultarRegistros() {
        String[] opciones = {"Entidades", "Paquetes", "Reservas", "Volver"};
        int opcion = mostrarMenuEnColumnas(
                "Consultas",
                "Seleccione qué información desea consultar:",
                opciones,
                COLUMNAS_SUBMENU
        );

        switch (opcion) {
            case 0:
                mostrarTexto("Personas y recursos", gestorEntidades.generarListadoDiferenciado());
                break;
            case 1:
                mostrarTexto("Paquetes turísticos", gestorTurismo.generarListadoPaquetes());
                break;
            case 2:
                mostrarTexto("Reservas", gestorTurismo.generarListadoReservas());
                break;
            default:
                break;
        }
    }

    private void buscarGlobal() {
        String texto = pedirTexto(
                "Ingrese RUT, nombre, patente, destino, código o palabra clave:",
                "Búsqueda global"
        );
        StringBuilder salida = new StringBuilder();

        List<Registrable> entidades = gestorEntidades.buscarPorTexto(texto);
        if (!entidades.isEmpty()) {
            salida.append("ENTIDADES\n");
            for (Registrable entidad : entidades) {
                salida.append("• ").append(entidad.mostrarResumen()).append('\n');
            }
        }

        List<PaqueteTuristico> paquetes = gestorTurismo.buscarPaquetesPorTexto(texto);
        if (!paquetes.isEmpty()) {
            salida.append("\nPAQUETES\n");
            for (PaqueteTuristico paquete : paquetes) {
                salida.append("• ").append(paquete.mostrarResumen()).append('\n');
            }
        }

        List<Reserva> reservas = gestorTurismo.buscarReservasPorCliente(texto);
        if (!reservas.isEmpty()) {
            salida.append("\nRESERVAS\n");
            for (Reserva reserva : reservas) {
                salida.append("• ").append(reserva.mostrarResumen()).append('\n');
            }
        }

        if (salida.length() == 0) {
            salida.append("No se encontraron coincidencias.");
        }
        mostrarTexto("Resultado de búsqueda", salida.toString());
    }

    private void cancelarReserva() {
        String codigo = pedirTexto("Código de la reserva:", "Cancelar reserva");
        gestorTurismo.cancelarReserva(codigo);
        JOptionPane.showMessageDialog(
                null,
                "La reserva fue cancelada correctamente.",
                "Reserva cancelada",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void cargarEntidades() throws Exception {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar archivo CSV o TXT");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos CSV/TXT", "csv", "txt"));
        int respuesta = selector.showOpenDialog(null);
        if (respuesta != JFileChooser.APPROVE_OPTION) {
            throw new OperacionCanceladaException();
        }

        Path ruta = selector.getSelectedFile().toPath();
        int cantidad = gestorEntidades.cargarDesdeArchivo(ruta);
        JOptionPane.showMessageDialog(
                null,
                "Se cargaron " + cantidad + " entidades nuevas.",
                "Carga completada",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void mostrarEstadisticas() {
        String contenido = "=== PERSONAS Y RECURSOS ===\n"
                + gestorEntidades.generarEstadisticas()
                + "\n\n=== PAQUETES Y RESERVAS ===\n"
                + gestorTurismo.generarEstadisticas();
        mostrarTexto("Estadísticas del sistema", contenido);
    }

    private DatosPersona solicitarDatosPersona(String titulo) {
        String rut = pedirTexto("RUT:", titulo);
        String nombre = pedirTexto("Nombre completo:", titulo);
        String telefono = pedirTexto("Teléfono:", titulo);
        String correo = pedirTexto("Correo electrónico:", titulo);
        String calle = pedirTexto("Calle:", titulo);
        String numero = pedirTexto("Número:", titulo);
        String comuna = pedirTexto("Comuna:", titulo);
        String region = pedirTexto("Región:", titulo);
        return new DatosPersona(rut, nombre, telefono, correo,
                new Direccion(calle, numero, comuna, region));
    }

    private <T extends Registrable> T buscarObligatorio(String identificador,
                                                         Class<T> tipo,
                                                         String nombreTipo) {
        T entidad = gestorEntidades.buscarPorIdentificador(identificador, tipo);
        if (entidad == null) {
            throw new EntidadNoEncontradaException(
                    "No se encontró el " + nombreTipo + " con identificador " + identificador + "."
            );
        }
        return entidad;
    }

    private void mostrarRegistroExitoso(Registrable entidad) {
        JOptionPane.showMessageDialog(
                null,
                "Registro agregado correctamente.\n\n" + entidad.mostrarResumen(),
                "Registro exitoso",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String pedirTexto(String mensaje, String titulo) {
        String valor = JOptionPane.showInputDialog(null, mensaje, titulo, JOptionPane.QUESTION_MESSAGE);
        if (valor == null) {
            throw new OperacionCanceladaException();
        }
        if (valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El dato ingresado no puede estar vacío.");
        }
        return valor.trim();
    }

    private int pedirEnteroPositivo(String mensaje, String titulo) {
        int valor = pedirEntero(mensaje, titulo);
        if (valor <= 0) {
            throw new IllegalArgumentException("El número debe ser mayor que cero.");
        }
        return valor;
    }

    private int pedirEnteroNoNegativo(String mensaje, String titulo) {
        int valor = pedirEntero(mensaje, titulo);
        if (valor < 0) {
            throw new IllegalArgumentException("El número no puede ser negativo.");
        }
        return valor;
    }

    private int pedirEntero(String mensaje, String titulo) {
        try {
            return Integer.parseInt(pedirTexto(mensaje, titulo));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Debe ingresar un número entero válido.");
        }
    }

    private double pedirDoublePositivo(String mensaje, String titulo) {
        try {
            double valor = Double.parseDouble(pedirTexto(mensaje, titulo).replace(',', '.'));
            if (valor <= 0) {
                throw new IllegalArgumentException("El número debe ser mayor que cero.");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Debe ingresar un número válido.");
        }
    }

    private LocalDate pedirFecha(String mensaje, String titulo) {
        try {
            return LocalDate.parse(pedirTexto(mensaje, titulo));
        } catch (Exception ex) {
            throw new IllegalArgumentException("La fecha debe usar el formato AAAA-MM-DD.");
        }
    }

    private LocalTime pedirHora(String mensaje, String titulo) {
        try {
            return LocalTime.parse(pedirTexto(mensaje, titulo));
        } catch (Exception ex) {
            throw new IllegalArgumentException("La hora debe usar el formato HH:mm.");
        }
    }

    private boolean pedirConfirmacion(String mensaje, String titulo) {
        int respuesta = JOptionPane.showConfirmDialog(
                null,
                mensaje,
                titulo,
                JOptionPane.YES_NO_CANCEL_OPTION
        );
        if (respuesta == JOptionPane.CANCEL_OPTION || respuesta == JOptionPane.CLOSED_OPTION) {
            throw new OperacionCanceladaException();
        }
        return respuesta == JOptionPane.YES_OPTION;
    }

    /**
     * Muestra un menú modal con botones distribuidos en una cuadrícula.
     * Esto evita que todos los botones aparezcan en una sola fila horizontal.
     */
    private int mostrarMenuEnColumnas(String titulo,
                                      String mensaje,
                                      String[] opciones,
                                      int columnas) {
        AtomicInteger seleccion = new AtomicInteger(-1);

        JDialog dialogo = new JDialog((Frame) null, titulo, true);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel contenedor = new JPanel(new BorderLayout(12, 12));
        contenedor.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel etiqueta = new JLabel(mensaje);
        contenedor.add(etiqueta, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new GridLayout(0, columnas, 12, 12));
        for (int i = 0; i < opciones.length; i++) {
            final int indice = i;
            JButton boton = new JButton(opciones[i]);
            boton.setPreferredSize(new Dimension(220, 46));
            boton.addActionListener(evento -> {
                seleccion.set(indice);
                dialogo.dispose();
            });
            panelBotones.add(boton);
        }

        contenedor.add(panelBotones, BorderLayout.CENTER);
        dialogo.setContentPane(contenedor);
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(null);
        dialogo.setVisible(true);

        return seleccion.get();
    }

    private void mostrarTexto(String titulo, String contenido) {
        JTextArea area = new JTextArea(contenido);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(900, 520));
        JOptionPane.showMessageDialog(null, scroll, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    private static class DatosPersona {
        private final String rut;
        private final String nombre;
        private final String telefono;
        private final String correo;
        private final Direccion direccion;

        private DatosPersona(String rut, String nombre, String telefono,
                             String correo, Direccion direccion) {
            this.rut = rut;
            this.nombre = nombre;
            this.telefono = telefono;
            this.correo = correo;
            this.direccion = direccion;
        }
    }

    private static class OperacionCanceladaException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
