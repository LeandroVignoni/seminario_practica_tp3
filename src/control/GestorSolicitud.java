package control;

import dao.SolicitanteDAO;
import dao.SolicitudDAO;
import modelo.Solicitud;
import modelo.Solicitante;
import java.sql.SQLException;
import java.util.List;

public class GestorSolicitud {
    private final SolicitanteDAO solicitanteDAO;
    private final SolicitudDAO solicitudDAO;

    public GestorSolicitud() {
        this.solicitanteDAO = new SolicitanteDAO();
        this.solicitudDAO   = new SolicitudDAO();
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
}
