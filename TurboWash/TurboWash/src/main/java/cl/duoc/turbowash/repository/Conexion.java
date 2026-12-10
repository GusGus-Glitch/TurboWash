package cl.duoc.turbowash.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3306/turbowash";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private Connection connection;

    public Conexion() {
    }

    // Se conecta la primera vez que se necesita y reutiliza esa misma conexión.
    public Connection getConnection() throws SQLException {
        try {
            if (connection == null || !connection.isValid(2)) {
                connection = DriverManager.getConnection(URL, USUARIO, CLAVE);
            }
        } catch (SQLException ex) {
            connection = null;
            throw new SQLException("No se pudo conectar con la base de datos. "
                    + "Revise que MySQL esté iniciado en XAMPP y que la base turbowash exista.", ex);
        }
        return connection;
    }
}
