// Vignoni Leandro DNI 39651446

package control;

import dao.SolicitanteDAO;
import dao.SolicitudDAO;
import modelo.Solicitud;
import modelo.Solicitante;
import util.GestorArchivos;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Capa de control (la "C" del patron MVC).
 *
 * Razonamiento de diseño:
 * - La vista (Swing) nunca habla directamente con los DAO ni con la base de datos.
 *   Toda peticion pasa por este gestor, que actua como fachada de la logica de
 *   negocio. Asi la interfaz queda desacoplada del almacenamiento: si manaña se
 *   cambiara MySQL por otra fuente de datos, la vista no se enteraria.
 * - Aqui viven las reglas de negocio y las validaciones (nombre obligatorio,
 *   monto positivo, estados validos). Los DAO solo saben de persistencia; el
 *   gestor es quien decide que es valido y que no. Esa separacion de
 *   responsabilidades es la que mantiene el codigo mantenible.
 * - Tambien es el lugar natural para los algoritmos propios (busqueda y
 *   ordenamiento implementados en Java), porque son operaciones de negocio
 *   sobre los datos ya traidos por los DAO, no detalles de persistencia.
 */
public class GestorSolicitud {
    // Se declaran 'final' porque el gestor depende SIEMPRE de estos dos DAO y
    // esa dependencia no debe reasignarse durante la vida del objeto
    // (composicion estable = menos errores).
    private final SolicitanteDAO solicitanteDAO;
    private final SolicitudDAO solicitudDAO;
    // Colaborador para la persistencia complementaria en archivos CSV. El gestor
    // coordina; el "como" de la I/O vive en GestorArchivos.
    private final GestorArchivos gestorArchivos;

    public GestorSolicitud() {
        this.solicitanteDAO = new SolicitanteDAO();
        this.solicitudDAO   = new SolicitudDAO();
        this.gestorArchivos = new GestorArchivos();
    }

    public void registrarSolicitante(Solicitante s) throws SQLException {
        if (s.getNombre() == null || s.getNombre().trim().isEmpty())
            throw new IllegalArgumentException("El nombre es obligatorio.");
        if (s.getNumeroIdentificacion() == null || s.getNumeroIdentificacion().trim().isEmpty())
            throw new IllegalArgumentException("El numero de identificacion es obligatorio.");
        if (!s.getNumeroIdentificacion().matches("\\d+"))
            throw new IllegalArgumentException("El numero de identificacion solo puede contener digitos.");
        if (s.getEdad() <= 0 || s.getEdad() > 120)
            throw new IllegalArgumentException("La edad ingresada no es valida.");
        solicitanteDAO.registrar(s);
    }

    public void registrarSolicitud(Solicitud s) throws SQLException {
        if (s.getMonto() <= 0)
            throw new IllegalArgumentException("El monto debe ser mayor a cero.");
        Solicitante sol = solicitanteDAO.buscarPorId(s.getSolicitanteId());
        if (sol == null)
            throw new IllegalArgumentException("No existe solicitante con ID: " + s.getSolicitanteId());
        solicitudDAO.registrar(s);
    }

    public void evaluarSolicitud(int id, String nuevoEstado) throws SQLException {
        Solicitud s = solicitudDAO.buscarPorId(id);
        if (s == null)
            throw new IllegalArgumentException("No existe solicitud con ID: " + id);
        if (!Solicitud.esEstadoValido(nuevoEstado))
            throw new IllegalArgumentException("Estado invalido: " + nuevoEstado);
        solicitudDAO.actualizarEstado(id, nuevoEstado);
    }

    public Solicitud consultarEstado(int id) throws SQLException {
        return solicitudDAO.buscarPorId(id);
    }

    public List<Solicitud> generarReporte() throws SQLException {
        return solicitudDAO.listarTodas();
    }

    public List<Solicitante> listarSolicitantes() throws SQLException {
        return solicitanteDAO.listarTodos();
    }

    public List<Solicitud> listarSolicitudes() throws SQLException {
        return solicitudDAO.listarTodas();
    }

    /**
     * Busqueda lineal implementada en Java (no delegada a SQL).
     *
     * Decision de diseño: en lugar de resolver la busqueda con un "WHERE nombre = ?"
     * en la base, traemos la lista completa con el DAO y la recorremos nosotros.
     * El objetivo es dejar a la vista el algoritmo de busqueda como codigo propio.
     * La busqueda lineal recorre la coleccion elemento por elemento comparando
     * hasta encontrar una coincidencia; es O(n) y no exige que los datos esten
     * ordenados, por eso es la mas simple y adecuada para una lista pequena.
     *
     * @return el primer solicitante cuyo nombre coincide (sin distinguir
     *         mayusculas/minusculas), o null si ninguno coincide.
     */
    public Solicitante buscarSolicitantePorNombre(String nombre) throws SQLException {
        if (nombre == null || nombre.trim().isEmpty())
            throw new IllegalArgumentException("Debe indicar un nombre para buscar.");

        // 1) Traemos TODOS los solicitantes; el filtrado lo hace Java, no la BD.
        List<Solicitante> solicitantes = solicitanteDAO.listarTodos();
        String objetivo = nombre.trim();

        // 2) Recorrido secuencial: revisamos un elemento por iteracion.
        for (int i = 0; i < solicitantes.size(); i++) {
            Solicitante actual = solicitantes.get(i);
            // 3) Comparacion del criterio de busqueda. Si coincide, devolvemos
            //    de inmediato (cortamos el recorrido: no hace falta seguir).
            if (actual.getNombre() != null &&
                actual.getNombre().equalsIgnoreCase(objetivo)) {
                return actual;
            }
        }

        // 4) Si el bucle termina sin retornar, no hubo coincidencias.
        return null;
    }

    /**
     * Ordenamiento implementado en Java (no delegado a "ORDER BY" ni a Collections.sort).
     *
     * Decision de diseño: el DAO devuelve las solicitudes ordenadas por id; aqui
     * las reordenamos por monto de mayor a menor con un algoritmo visible
     * (bubble sort / ordenamiento de burbuja). Se eligio burbuja por ser el mas
     * didactico: compara pares adyacentes y los intercambia si estan en el orden
     * incorrecto, repitiendo pasadas hasta que la lista queda ordenada.
     *
     * @return la lista de solicitudes ordenada de mayor a menor monto.
     */
    public List<Solicitud> ordenarSolicitudesPorMonto() throws SQLException {
        List<Solicitud> solicitudes = solicitudDAO.listarTodas();
        int n = solicitudes.size();

        // Pasada externa: tras cada pasada, el menor monto "burbujea" al final,
        // por lo que la porcion ya ordenada al final crece de a uno.
        for (int i = 0; i < n - 1; i++) {
            // 'huboIntercambio' permite cortar antes si en una pasada completa
            // no se movio nada: significa que la lista ya esta ordenada.
            boolean huboIntercambio = false;

            // Pasada interna: comparamos pares adyacentes. El "- i" evita
            // revisar la cola que ya quedo ordenada en pasadas anteriores.
            for (int j = 0; j < n - 1 - i; j++) {
                Solicitud actual    = solicitudes.get(j);
                Solicitud siguiente = solicitudes.get(j + 1);

                // Orden DESCENDENTE: si el actual es menor que el siguiente,
                // estan desordenados y los intercambiamos de lugar.
                if (actual.getMonto() < siguiente.getMonto()) {
                    solicitudes.set(j, siguiente);
                    solicitudes.set(j + 1, actual);
                    huboIntercambio = true;
                }
            }

            // Optimizacion del bubble sort: si la pasada no intercambio nada,
            // ya no queda nada por ordenar y salimos del bucle.
            if (!huboIntercambio) break;
        }

        return solicitudes;
    }

    /**
     * Metodo puente hacia la persistencia en archivo (exportar/guardar).
     *
     * Decision de diseno: el gestor obtiene las solicitudes via DAO (fuente de
     * verdad = MySQL) y delega la escritura del CSV a GestorArchivos. Mantiene
     * la regla de que la vista no habla ni con el DAO ni con la I/O directamente.
     */
    public void exportarSolicitudesAArchivo(String ruta) throws SQLException, IOException {
        List<Solicitud> solicitudes = solicitudDAO.listarTodas();
        gestorArchivos.exportarSolicitudes(solicitudes, ruta);
    }

    /**
     * Metodo puente hacia la persistencia en archivo (importar/recuperar).
     *
     * Decision de diseno: delega la lectura del CSV a GestorArchivos y devuelve la
     * lista para que la vista la muestre. Es persistencia complementaria: leer un
     * archivo no altera la base de datos.
     */
    public List<Solicitud> importarSolicitudesDeArchivo(String ruta) throws IOException {
        return gestorArchivos.leerSolicitudes(ruta);
    }
}
