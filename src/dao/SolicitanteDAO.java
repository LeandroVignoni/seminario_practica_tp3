// Vignoni Leandro DNI 39651446

package dao;

import db.ConexionDB;
import modelo.Solicitante;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de Solicitante.
 *
 * Razonamiento de diseño:
 * - El patron DAO aisla TODO el SQL y los detalles de JDBC en un solo lugar. El
 *   resto del programa trabaja con objetos Solicitante y nunca ve un ResultSet
 *   ni una sentencia SQL. Si cambiara el motor o el esquema, el impacto queda
 *   contenido aqui.
 * - Cada metodo usa try-with-resources para garantizar que Statement y ResultSet
 *   se cierren siempre, aun si hay error (gestion segura de recursos).
 * - Se usa PreparedStatement con parametros (?) en vez de concatenar strings:
 *   previene inyeccion SQL y maneja bien tipos como fechas y numeros.
 */
public class SolicitanteDAO {

    public void registrar(Solicitante s) throws SQLException {
        String sql = "INSERT INTO solicitantes (nombre, numero_identificacion, edad, genero, situacion_laboral, situacion_familiar) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getNumeroIdentificacion());
            ps.setInt(3, s.getEdad());
            ps.setString(4, s.getGenero());
            ps.setString(5, s.getSituacionLaboral());
            ps.setString(6, s.getSituacionFamiliar());
            ps.executeUpdate();
        }
    }

    public List<Solicitante> listarTodos() throws SQLException {
        List<Solicitante> lista = new ArrayList<>();
        String sql = "SELECT * FROM solicitantes ORDER BY solicitante_id";
        try (Connection con = ConexionDB.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public Solicitante buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM solicitantes WHERE solicitante_id = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    // Traduce una fila del ResultSet a un objeto del modelo. Centralizar este
    // "mapeo" evita repetir la conversion en cada consulta y mantiene un unico
    // punto de verdad sobre como se construye un Solicitante desde la BD.
    private Solicitante mapear(ResultSet rs) throws SQLException {
        return new Solicitante(
            rs.getInt("solicitante_id"),
            rs.getString("nombre"),
            rs.getString("numero_identificacion"),
            rs.getInt("edad"),
            rs.getString("genero"),
            rs.getString("situacion_laboral"),
            rs.getString("situacion_familiar")
        );
    }
}
