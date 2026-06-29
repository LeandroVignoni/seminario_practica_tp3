// Vignoni Leandro DNI 39651446

package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Acceso centralizado a la base de datos mediante el patron SINGLETON.
 *
 * Razonamiento de diseño:
 * - Abrir una conexion JDBC es costoso. En lugar de que cada DAO cree la suya,
 *   se mantiene UNA sola conexion compartida y reutilizable para toda la app.
 * - El constructor es privado para impedir que otras clases hagan "new" y
 *   creen conexiones paralelas: la unica forma de obtenerla es getConexion().
 * - Asi tambien se concentra en un solo lugar la configuracion sensible (URL,
 *   usuario, password) y el manejo del driver, cumpliendo el principio de
 *   responsabilidad unica.
 */
public class ConexionDB {
    private static final String URL      = "jdbc:mysql://localhost:3306/capitalend?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO  = "root";
    private static final String PASSWORD = "12345678";

    // Referencia estatica unica: el corazon del Singleton.
    private static Connection instancia = null;

    // Constructor privado: nadie fuera de la clase puede instanciarla.
    private ConexionDB() {}

    public static Connection getConexion() throws SQLException {
        try {
            // Inicializacion perezosa: la conexion se crea recien la primera vez
            // que se pide, y se reutiliza despues. Tambien se reabre si quedo
            // cerrada, para tolerar caidas o cierres previos.
            if (instancia == null || instancia.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                instancia = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL no encontrado. Verificar que el JAR del conector este en el classpath.", e);
        }
        return instancia;
    }

    public static void cerrar() {
        try {
            if (instancia != null && !instancia.isClosed()) instancia.close();
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexion: " + e.getMessage());
        }
    }
}
