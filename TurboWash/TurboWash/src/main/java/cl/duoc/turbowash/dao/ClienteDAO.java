package cl.duoc.turbowash.dao;

import cl.duoc.turbowash.model.Cliente;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteDAO implements IClienteDAO {

    private final Conexion conexion = new Conexion();

    public ClienteDAO() {
    }

    @Override
    public Cliente findByRut(String rut) throws SQLException {
        String query = "select rut, nombre, telefono from cliente where rut = ?";

        PreparedStatement st = conexion.getConnection().prepareStatement(query);
        st.setString(1, rut);
        ResultSet rs = st.executeQuery();

        if (rs.next()) {
            return new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
        }
        return null;
    }

    @Override
    public boolean add(Cliente nuevo) throws SQLException {
        String query = "insert into cliente (rut, nombre, telefono) values (?,?,?)";

        PreparedStatement st = conexion.getConnection().prepareStatement(query);
        st.setString(1, nuevo.getRut());
        st.setString(2, nuevo.getNombre());
        st.setString(3, nuevo.getTelefono());
        int row = st.executeUpdate();

        return row > 0;
    }
}
