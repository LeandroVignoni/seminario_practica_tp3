// Vignoni Leandro DNI 39651446
package vista;

import control.GestorSolicitud;
import modelo.Solicitud;
import modelo.Solicitante;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Capa de vista (la "V" del patron MVC).
 *
 * Razonamiento de diseño:
 * - Esta clase SOLO se ocupa de la interaccion con el usuario: dibujar la
 *   ventana, recoger datos y mostrar resultados. No contiene logica de negocio
 *   ni acceso a datos; para eso delega todo en GestorSolicitud. Esa frontera
 *   clara es la esencia de MVC y permite que la interfaz cambie sin tocar las
 *   reglas del sistema.
 * - El manejo de excepciones se concentra aqui porque es donde se le puede
 *   comunicar el problema al usuario. El gestor y los DAO propagan SQLException
 *   e IllegalArgumentException hacia arriba; la vista las captura y las traduce
 *   a mensajes entendibles.
 */
public class MenuCapitaLend extends JFrame {
    // 'gestor' es el unico punto de contacto de la vista con la logica de
    // negocio: encapsulamiento de responsabilidades entre capas.
    private final GestorSolicitud gestor;
    private JTextArea areaResultados;

    public MenuCapitaLend() {
        gestor = new GestorSolicitud();
        inicializarUI();
    }

    private void inicializarUI() {
        setTitle("CapitaLend - Sistema de Gestion Crediticia");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel titulo = new JLabel("CapitaLend - Gestion de Operaciones Crediticias", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 17));
        titulo.setForeground(new Color(30, 80, 130));
        titulo.setBorder(new EmptyBorder(0, 0, 8, 0));
        panelPrincipal.add(titulo, BorderLayout.NORTH);

        // GridLayout de 11 filas: una por cada opcion del menu.
        JPanel panelMenu = new JPanel(new GridLayout(11, 1, 4, 4));
        panelMenu.setBorder(BorderFactory.createTitledBorder("Menu"));
        panelMenu.setPreferredSize(new Dimension(230, 0));

        JButton btnRegSolicitante   = boton("1. Registrar solicitante");
        JButton btnListSolicitantes = boton("2. Listar solicitantes");
        JButton btnRegSolicitud     = boton("3. Registrar solicitud");
        JButton btnListSolicitudes  = boton("4. Listar solicitudes");
        JButton btnEvaluar          = boton("5. Evaluar solicitud");
        JButton btnConsultar        = boton("6. Consultar estado");
        JButton btnReporte          = boton("7. Generar reporte");
        JButton btnBuscarNombre     = boton("8. Buscar solicitante por nombre");
        JButton btnOrdenarMonto     = boton("9. Ordenar solicitudes por monto");
        JButton btnExportarCsv      = boton("10. Exportar solicitudes a CSV");
        JButton btnImportarCsv      = boton("11. Importar solicitudes desde CSV");

        panelMenu.add(btnRegSolicitante);
        panelMenu.add(btnListSolicitantes);
        panelMenu.add(btnRegSolicitud);
        panelMenu.add(btnListSolicitudes);
        panelMenu.add(btnEvaluar);
        panelMenu.add(btnConsultar);
        panelMenu.add(btnReporte);
        panelMenu.add(btnBuscarNombre);
        panelMenu.add(btnOrdenarMonto);
        panelMenu.add(btnExportarCsv);
        panelMenu.add(btnImportarCsv);

        areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        areaResultados.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaResultados.setMargin(new Insets(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(areaResultados);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultados"));

        panelPrincipal.add(panelMenu, BorderLayout.WEST);
        panelPrincipal.add(scroll, BorderLayout.CENTER);
        add(panelPrincipal);

        btnRegSolicitante.addActionListener(e -> accionRegistrarSolicitante());
        btnListSolicitantes.addActionListener(e -> accionListarSolicitantes());
        btnRegSolicitud.addActionListener(e -> accionRegistrarSolicitud());
        btnListSolicitudes.addActionListener(e -> accionListarSolicitudes());
        btnEvaluar.addActionListener(e -> accionEvaluarSolicitud());
        btnConsultar.addActionListener(e -> accionConsultarEstado());
        btnReporte.addActionListener(e -> accionGenerarReporte());
        btnBuscarNombre.addActionListener(e -> accionBuscarSolicitantePorNombre());
        btnOrdenarMonto.addActionListener(e -> accionOrdenarSolicitudesPorMonto());
        btnExportarCsv.addActionListener(e -> accionExportarCsv());
        btnImportarCsv.addActionListener(e -> accionImportarCsv());

        mostrar("Bienvenido al sistema CapitaLend.\nSeleccione una opcion del menu para comenzar.");
    }

    private JButton boton(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(new Color(30, 80, 130));
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void accionRegistrarSolicitante() {
        try {
            String nombre = pedir("Nombre completo:");
            if (nombre == null) return;

            String dni = pedir("Numero de identificacion (solo digitos):");
            if (dni == null) return;

            String edadStr = pedir("Edad:");
            if (edadStr == null) return;
            int edad = Integer.parseInt(edadStr);

            String[] generos = {"Masculino", "Femenino", "Otro"};
            String genero = (String) JOptionPane.showInputDialog(this,
                "Genero:", "Registrar solicitante",
                JOptionPane.QUESTION_MESSAGE, null, generos, generos[0]);
            if (genero == null) return;

            String situacionLaboral = pedir("Situacion laboral (ej: informal, cuentapropista):");
            if (situacionLaboral == null) return;

            String situacionFamiliar = pedir("Situacion familiar (ej: casado, soltero):");
            if (situacionFamiliar == null) return;

            Solicitante s = new Solicitante(nombre, dni, edad, genero, situacionLaboral, situacionFamiliar);
            gestor.registrarSolicitante(s);
            mostrar("Solicitante registrado correctamente.\n\n" + s.mostrarInfo());

        } catch (NumberFormatException e) {
            error("La edad debe ser un numero entero valido.");
        } catch (IllegalArgumentException e) {
            error("Validacion fallida: " + e.getMessage());
        } catch (SQLException e) {
            error("Error de base de datos: " + e.getMessage());
        }
    }

    private void accionListarSolicitantes() {
        try {
            List<Solicitante> lista = gestor.listarSolicitantes();
            if (lista.isEmpty()) { mostrar("No hay solicitantes registrados."); return; }

            StringBuilder sb = new StringBuilder("=== SOLICITANTES REGISTRADOS (" + lista.size() + ") ===\n\n");
            for (Solicitante s : lista) sb.append(s.mostrarInfo()).append("\n");
            mostrar(sb.toString());
        } catch (SQLException e) {
            error("Error al obtener solicitantes: " + e.getMessage());
        }
    }

    private void accionRegistrarSolicitud() {
        try {
            List<Solicitante> solicitantes = gestor.listarSolicitantes();
            if (solicitantes.isEmpty()) {
                error("No hay solicitantes. Registre uno primero.");
                return;
            }

            String[] opciones = solicitantes.stream()
                .map(s -> "ID " + s.getId() + " - " + s.getNombre())
                .toArray(String[]::new);

            String seleccion = (String) JOptionPane.showInputDialog(this,
                "Seleccione el solicitante:", "Registrar solicitud",
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
            if (seleccion == null) return;

            int idx = Arrays.asList(opciones).indexOf(seleccion);
            int solicitanteId = solicitantes.get(idx).getId();

            String montoStr = pedir("Monto solicitado ($):");
            if (montoStr == null) return;
            double monto = Double.parseDouble(montoStr);

            String obs = pedir("Destino u observaciones del credito:");
            if (obs == null) return;

            Solicitud sol = new Solicitud(1, solicitanteId, monto, obs);
            gestor.registrarSolicitud(sol);
            mostrar("Solicitud registrada.\n\nSolicitante ID: " + solicitanteId +
                    "\nMonto: $" + String.format("%.2f", monto) +
                    "\nEstado inicial: PENDIENTE");

        } catch (NumberFormatException e) {
            error("El monto debe ser un numero valido.");
        } catch (IllegalArgumentException e) {
            error("Validacion fallida: " + e.getMessage());
        } catch (SQLException e) {
            error("Error de base de datos: " + e.getMessage());
        }
    }

    private void accionListarSolicitudes() {
        try {
            List<Solicitud> lista = gestor.listarSolicitudes();
            if (lista.isEmpty()) { mostrar("No hay solicitudes registradas."); return; }

            StringBuilder sb = new StringBuilder("=== SOLICITUDES REGISTRADAS (" + lista.size() + ") ===\n\n");

            // Recorrido con Iterator explicito en vez de for-each. El for-each es
            // azucar sintactico que internamente usa exactamente este mecanismo:
            // se pide el iterador a la coleccion, se pregunta si quedan elementos
            // con hasNext() y se obtiene el siguiente con next(). Hacerlo a mano
            // deja a la vista el uso directo del patron Iterator.
            Iterator<Solicitud> it = lista.iterator();
            while (it.hasNext()) {
                Solicitud s = it.next();
                sb.append(s.toString()).append("\n");
            }
            mostrar(sb.toString());
        } catch (SQLException e) {
            error("Error al obtener solicitudes: " + e.getMessage());
        }
    }

    private void accionEvaluarSolicitud() {
        try {
            String idStr = pedir("ID de la solicitud a evaluar:");
            if (idStr == null) return;
            int id = Integer.parseInt(idStr);

            Solicitud s = gestor.consultarEstado(id);
            if (s == null) { error("No existe solicitud con ID: " + id); return; }

            mostrar("Solicitud encontrada:\n\n" + s.toString());

            String[] estados = {Solicitud.PENDIENTE, Solicitud.EN_EVALUACION,
                                 Solicitud.APROBADA, Solicitud.RECHAZADA};
            String nuevoEstado = (String) JOptionPane.showInputDialog(this,
                "Nuevo estado para solicitud #" + id + ":", "Evaluar solicitud",
                JOptionPane.QUESTION_MESSAGE, null, estados, s.getEstado());
            if (nuevoEstado == null) return;

            gestor.evaluarSolicitud(id, nuevoEstado);
            mostrar("Estado actualizado.\n\nSolicitud #" + id +
                    " -> " + nuevoEstado.toUpperCase());

        } catch (NumberFormatException e) {
            error("El ID debe ser un numero entero.");
        } catch (IllegalArgumentException e) {
            error("Validacion fallida: " + e.getMessage());
        } catch (SQLException e) {
            error("Error de base de datos: " + e.getMessage());
        }
    }

    private void accionConsultarEstado() {
        try {
            String idStr = pedir("ID de la solicitud a consultar:");
            if (idStr == null) return;
            int id = Integer.parseInt(idStr);

            Solicitud s = gestor.consultarEstado(id);
            if (s == null) {
                mostrar("No se encontro solicitud con ID: " + id);
            } else {
                mostrar("=== DETALLE DE SOLICITUD ===\n\n" + s.toString());
            }
        } catch (NumberFormatException e) {
            error("El ID debe ser un numero entero.");
        } catch (SQLException e) {
            error("Error de base de datos: " + e.getMessage());
        }
    }

    private void accionGenerarReporte() {
        try {
            List<Solicitud> lista = gestor.generarReporte();
            if (lista.isEmpty()) { mostrar("No hay operaciones para reportar."); return; }

            long pendientes   = lista.stream().filter(s -> Solicitud.PENDIENTE.equals(s.getEstado())).count();
            long enEvaluacion = lista.stream().filter(s -> Solicitud.EN_EVALUACION.equals(s.getEstado())).count();
            long aprobadas    = lista.stream().filter(s -> Solicitud.APROBADA.equals(s.getEstado())).count();
            long rechazadas   = lista.stream().filter(s -> Solicitud.RECHAZADA.equals(s.getEstado())).count();
            double totalMonto = lista.stream().mapToDouble(Solicitud::getMonto).sum();

            StringBuilder sb = new StringBuilder();
            sb.append("=== REPORTE DE OPERACIONES CREDITICIAS ===\n\n");
            sb.append("Total solicitudes:       ").append(lista.size()).append("\n");
            sb.append("Monto total solicitado:  $").append(String.format("%.2f", totalMonto)).append("\n\n");
            sb.append("--- Resumen por estado ---\n");
            sb.append("Pendientes:    ").append(pendientes).append("\n");
            sb.append("En evaluacion: ").append(enEvaluacion).append("\n");
            sb.append("Aprobadas:     ").append(aprobadas).append("\n");
            sb.append("Rechazadas:    ").append(rechazadas).append("\n\n");
            sb.append("--- Detalle completo ---\n");
            for (Solicitud s : lista) sb.append(s.toString()).append("\n");
            mostrar(sb.toString());

        } catch (SQLException e) {
            error("Error al generar reporte: " + e.getMessage());
        }
    }

    // Opcion 8: dispara la busqueda lineal implementada en el gestor. La vista
    // solo pide el nombre y muestra el resultado; el algoritmo vive en el control.
    private void accionBuscarSolicitantePorNombre() {
        try {
            String nombre = pedir("Nombre del solicitante a buscar:");
            if (nombre == null) return;

            Solicitante encontrado = gestor.buscarSolicitantePorNombre(nombre);
            if (encontrado == null) {
                mostrar("No se encontro ningun solicitante con el nombre: " + nombre);
            } else {
                mostrar("=== SOLICITANTE ENCONTRADO ===\n\n" + encontrado.mostrarInfo());
            }
        } catch (IllegalArgumentException e) {
            error("Validacion fallida: " + e.getMessage());
        } catch (SQLException e) {
            error("Error de base de datos: " + e.getMessage());
        }
    }

    // Opcion 9: pide al gestor las solicitudes ya ordenadas por monto (bubble
    // sort en Java) y las lista de mayor a menor.
    private void accionOrdenarSolicitudesPorMonto() {
        try {
            List<Solicitud> lista = gestor.ordenarSolicitudesPorMonto();
            if (lista.isEmpty()) { mostrar("No hay solicitudes para ordenar."); return; }

            StringBuilder sb = new StringBuilder(
                "=== SOLICITUDES ORDENADAS POR MONTO (mayor a menor) ===\n\n");
            for (Solicitud s : lista) sb.append(s.toString()).append("\n");
            mostrar(sb.toString());
        } catch (SQLException e) {
            error("Error al ordenar solicitudes: " + e.getMessage());
        }
    }

    // Opcion 10: exporta las solicitudes a un archivo CSV (persistencia
    // complementaria a MySQL). JFileChooser permite elegir donde guardar.
    private void accionExportarCsv() {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Exportar solicitudes a CSV");
            chooser.setSelectedFile(new File("solicitudes.csv"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

            String ruta = chooser.getSelectedFile().getAbsolutePath();
            // Conveniencia: aseguramos la extension .csv si el usuario no la puso.
            if (!ruta.toLowerCase().endsWith(".csv")) ruta += ".csv";

            gestor.exportarSolicitudesAArchivo(ruta);
            mostrar("Solicitudes exportadas correctamente a:\n" + ruta);

        } catch (IOException e) {
            error("Error de escritura del archivo: " + e.getMessage());
        } catch (SQLException e) {
            error("Error de base de datos: " + e.getMessage());
        }
    }

    // Opcion 11: importa solicitudes desde un archivo CSV y las muestra. Leer un
    // archivo no modifica la base de datos: es solo recuperacion de informacion.
    private void accionImportarCsv() {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Importar solicitudes desde CSV");
            if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

            String ruta = chooser.getSelectedFile().getAbsolutePath();
            List<Solicitud> lista = gestor.importarSolicitudesDeArchivo(ruta);
            if (lista.isEmpty()) { mostrar("El archivo no contiene solicitudes."); return; }

            StringBuilder sb = new StringBuilder(
                "=== SOLICITUDES IMPORTADAS DESDE CSV (" + lista.size() + ") ===\n\n");
            for (Solicitud s : lista) sb.append(s.toString()).append("\n");
            mostrar(sb.toString());

        } catch (java.io.FileNotFoundException e) {
            error("Archivo no encontrado: " + e.getMessage());
        } catch (NumberFormatException e) {
            error("El archivo tiene datos numericos invalidos: " + e.getMessage());
        } catch (IOException e) {
            error("Error de lectura del archivo: " + e.getMessage());
        }
    }

    private String pedir(String mensaje) {
        return JOptionPane.showInputDialog(this, mensaje);
    }

    private void mostrar(String texto) {
        areaResultados.setText(texto);
    }

    private void error(String mensaje) {
        areaResultados.setText("Error: " + mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
