package cl.duoc.turbowash.dao;

import cl.duoc.turbowash.model.Cliente;
import cl.duoc.turbowash.model.LavadoExpress;
import cl.duoc.turbowash.model.LavadoFull;
import cl.duoc.turbowash.model.OrdenLavado;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class OrdenLavadoDAO implements IOrdenLavadoDAO {

    @Override
    public List<OrdenLavado> findAll() throws SQLException {
        List<OrdenLavado> lista = new ArrayList<>();

        String query = "select o.codigo, o.patente, o.tipo_vehiculo, o.estado, o.tipo_servicio, "
                + "o.tipo_cera, o.nivel_suciedad, o.cantidad_asientos, o.sanitizado, "
                + "c.rut, c.nombre, c.telefono "
                + "from orden_lavado o "
                + "inner join cliente c on o.rut_cliente = c.rut "
                + "order by o.codigo";

        try (Conexion conexion = new Conexion();
             PreparedStatement st = conexion.getConnection().prepareStatement(query);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));

                OrdenLavado orden;
                if (rs.getString("tipo_servicio").equals("Express")) {
                    orden = new LavadoExpress(rs.getString("codigo"), rs.getString("patente"),
                            rs.getString("tipo_vehiculo"), cliente,
                            rs.getString("tipo_cera"), rs.getInt("nivel_suciedad"));
                } else {
                    orden = new LavadoFull(rs.getString("codigo"), rs.getString("patente"),
                            rs.getString("tipo_vehiculo"), cliente,
                            rs.getInt("cantidad_asientos"), rs.getString("sanitizado"));
                }
                orden.setEstado(rs.getString("estado"));

                lista.add(orden);
            }
        }
        return lista;
    }

    @Override
    public boolean add(OrdenLavado nueva) throws SQLException {
        String query = "insert into orden_lavado (codigo, patente, tipo_vehiculo, estado, tipo_servicio, "
                + "tipo_cera, nivel_suciedad, cantidad_asientos, sanitizado, rut_cliente) "
                + "values (?,?,?,?,?,?,?,?,?,?)";

        try (Conexion conexion = new Conexion();
             PreparedStatement st = conexion.getConnection().prepareStatement(query)) {
            st.setString(1, nueva.getCodigo());
            st.setString(2, nueva.getPatente());
            st.setString(3, nueva.getTipoVehiculo());
            st.setString(4, nueva.getEstado());

            st.setNull(6, Types.VARCHAR);
            st.setNull(7, Types.INTEGER);
            st.setNull(8, Types.INTEGER);
            st.setNull(9, Types.VARCHAR);
            if (nueva instanceof LavadoExpress) {
                LavadoExpress express = (LavadoExpress) nueva;
                st.setString(5, "Express");
                st.setString(6, express.getTipoCera());
                st.setInt(7, express.getNivelSuciedad());
            } else if (nueva instanceof LavadoFull) {
                LavadoFull full = (LavadoFull) nueva;
                st.setString(5, "Full");
                st.setInt(8, full.getCantidadAsientos());
                st.setString(9, full.getSanitizado());
            }

            st.setString(10, nueva.getCliente().getRut());
            return st.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(OrdenLavado orden) throws SQLException {
        String query = "update orden_lavado set patente = ?, tipo_vehiculo = ?, tipo_cera = ?, nivel_suciedad = ?, "
                + "cantidad_asientos = ?, sanitizado = ?, rut_cliente = ? where codigo = ?";

        try (Conexion conexion = new Conexion();
             PreparedStatement st = conexion.getConnection().prepareStatement(query)) {
            st.setString(1, orden.getPatente());
            st.setString(2, orden.getTipoVehiculo());

            st.setNull(3, Types.VARCHAR);
            st.setNull(4, Types.INTEGER);
            st.setNull(5, Types.INTEGER);
            st.setNull(6, Types.VARCHAR);
            if (orden instanceof LavadoExpress) {
                LavadoExpress express = (LavadoExpress) orden;
                st.setString(3, express.getTipoCera());
                st.setInt(4, express.getNivelSuciedad());
            } else if (orden instanceof LavadoFull) {
                LavadoFull full = (LavadoFull) orden;
                st.setInt(5, full.getCantidadAsientos());
                st.setString(6, full.getSanitizado());
            }

            st.setString(7, orden.getCliente().getRut());
            st.setString(8, orden.getCodigo());
            return st.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateEstado(String codigo, String estado) throws SQLException {
        String query = "update orden_lavado set estado = ? where codigo = ?";

        try (Conexion conexion = new Conexion();
             PreparedStatement st = conexion.getConnection().prepareStatement(query)) {
            st.setString(1, estado);
            st.setString(2, codigo);
            return st.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteByID(String codigo) throws SQLException {
        String query = "delete from orden_lavado where codigo = ?";

        try (Conexion conexion = new Conexion();
             PreparedStatement st = conexion.getConnection().prepareStatement(query)) {
            st.setString(1, codigo);
            return st.executeUpdate() > 0;
        }
    }
}
