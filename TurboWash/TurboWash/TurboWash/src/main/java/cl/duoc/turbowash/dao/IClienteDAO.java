package cl.duoc.turbowash.dao;

import cl.duoc.turbowash.model.Cliente;

import java.sql.SQLException;

public interface IClienteDAO {

    Cliente findByRut(String rut) throws SQLException;

    boolean add(Cliente nuevo) throws SQLException;

    boolean update(Cliente cliente) throws SQLException;
}
