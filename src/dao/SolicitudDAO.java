// Vignoni Leandro DNI 39651446

package dao;

import db.ConexionDB;
import modelo.Solicitud;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de Solicitud.
 *
 * Razonamiento de diseño:
 * - Misma idea que SolicitanteDAO: encapsula el acceso a la tabla 'solicitudes'
 *   y expone operaciones en terminos de objetos del modelo, no de SQL.
 * - El SQL aqui ordena por id (orden natural de insercion); el ordenamiento por
 *   monto NO se resuelve con ORDER BY sino con un algoritmo en Java en la capa de
 *   control, para evidenciar el algoritmo como codigo propio.
 * - Nota: 'mapear' y la validacion de estado conviven con la persistencia para
 *   mantener consistente lo que entra y sale de la tabla.
 */
public class SolicitudDAO {

    public void registrar(Solicitud s) throws SQLException {
        String sql = "INSERT INTO solicitudes (asesor_id, solicitante_id, fecha, estado, monto, observaciones) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, s.getAsesorId());
            ps.setInt(2, s.getSolicitanteId());
            ps.setDate(3, new java.sql.Date(s.getFecha().getTime()));
            ps.setString(4, s.getEstado());
            ps.setDouble(5, s.getMonto());
            ps.setString(6, s.getObservaciones());
            ps.executeUpdate();
        }
    }

    public void actualizarEstado(int id, String nuevoEstado) throws SQLException {
        if (!Solicitud.esEstadoValido(nuevoEstado))
            throw new IllegalArgumentException("Estado invalido: " + nuevoEstado);
        String sql = "UPDATE solicitudes SET estado = ? WHERE solicitud_id = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public Solicitud buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM solicitudes WHERE solicitud_id = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public List<Solicitud> listarTodas() throws SQLException {
        List<Solicitud> lista = new ArrayList<>();
        String sql = "SELECT * FROM solicitudes ORDER BY solicitud_id";
        try (Connection con = ConexionDB.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // Convierte una fila de la tabla en un objeto Solicitud del modelo.
    private Solicitud mapear(ResultSet rs) throws SQLException {
        return new Solicitud(
            rs.getInt("solicitud_id"),
            rs.getInt("asesor_id"),
            rs.getInt("solicitante_id"),
            rs.getDate("fecha"),
            rs.getString("estado"),
            rs.getDouble("monto"),
            rs.getString("observaciones")
        );
    }
}
