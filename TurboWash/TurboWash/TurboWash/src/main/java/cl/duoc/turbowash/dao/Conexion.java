package cl.duoc.turbowash.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion implements AutoCloseable {

    private static final String URL = "jdbc:mysql://localhost:3306/turbowash";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private Connection connection;

    public Conexion() {
    }

    // Ahora habilitamos que se cierre la conexion al dejar de utilizarla
    public Connection getConnection() throws SQLException {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(URL, USUARIO, CLAVE);
            } catch (SQLException ex) {
                throw new SQLException("No se pudo conectar con la base de datos. "
                        + "Revise que MySQL esté iniciado en XAMPP y que la base turbowash exista.", ex);
            }
        }
        return connection;
    }

    @Override
    public void close() throws SQLException {
        if (connection != null) {
            try {
                connection.close();
            } finally {
                connection = null;
            }
        }
    }
}
