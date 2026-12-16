package cl.duoc.turbowash.dao;

import cl.duoc.turbowash.model.OrdenLavado;

import java.sql.SQLException;
import java.util.List;

public interface IOrdenLavadoDAO {

    List<OrdenLavado> findAll() throws SQLException;

    boolean add(OrdenLavado nueva) throws SQLException;

    boolean update(OrdenLavado orden) throws SQLException;

    boolean updateEstado(String codigo, String estado) throws SQLException;

    boolean deleteByID(String codigo) throws SQLException;
}
