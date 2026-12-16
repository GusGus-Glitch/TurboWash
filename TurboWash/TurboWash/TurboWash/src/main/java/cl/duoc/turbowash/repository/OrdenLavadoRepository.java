package cl.duoc.turbowash.repository;

import cl.duoc.turbowash.dao.IClienteDAO;
import cl.duoc.turbowash.dao.IOrdenLavadoDAO;
import cl.duoc.turbowash.model.Cliente;
import cl.duoc.turbowash.model.LavadoExpress;
import cl.duoc.turbowash.model.OrdenLavado;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;

public class OrdenLavadoRepository {

    private final IOrdenLavadoDAO ordenDAO;
    private final IClienteDAO clienteDAO;
    private final ObservableList<OrdenLavado> ordenes = FXCollections.observableArrayList();

    public OrdenLavadoRepository(IOrdenLavadoDAO ordenDAO, IClienteDAO clienteDAO) {
        this.ordenDAO = ordenDAO;
        this.clienteDAO = clienteDAO;
    }

    public ObservableList<OrdenLavado> getOrdenes() {
        return ordenes;
    }

    public void cargar() throws SQLException {
        ordenes.setAll(ordenDAO.findAll());
    }

    public void registrar(OrdenLavado nueva) throws SQLException {
        Cliente existente = clienteDAO.findByRut(nueva.getCliente().getRut());
        if (existente == null) {
            if (!clienteDAO.add(nueva.getCliente())) {
                throw new SQLException("No se pudo registrar el cliente.");
            }
        } else {
            nueva.setCliente(existente);
        }

        if (!ordenDAO.add(nueva)) {
            throw new SQLException("No se pudo registrar la orden " + nueva.getCodigo() + ".");
        }
        ordenes.add(nueva);
    }

    public void actualizar(OrdenLavado original, OrdenLavado nueva) throws SQLException {
        int indice = ordenes.indexOf(original);
        if (indice < 0) {
            throw new SQLException("La orden " + original.getCodigo() + " ya no está en la lista.");
        }

        Cliente cliente = nueva.getCliente();
        boolean mismoCliente = original.getCliente().getRut().equals(cliente.getRut());

        if (mismoCliente) {
            if (!clienteDAO.update(cliente)) {
                throw new SQLException("No se actualizó ninguna fila: el cliente " + cliente.getRut() + " ya no existe.");
            }
        } else {
            Cliente existente = clienteDAO.findByRut(cliente.getRut());
            if (existente == null) {
                if (!clienteDAO.add(cliente)) {
                    throw new SQLException("No se pudo registrar el cliente.");
                }
            } else {
                cliente = existente;
                nueva.setCliente(existente);
            }
        }

        if (!ordenDAO.update(nueva)) {
            throw new SQLException("No se actualizó ninguna fila: la orden " + nueva.getCodigo() + " ya no existe.");
        }

        ordenes.set(indice, nueva);
        if (mismoCliente) {
            for (OrdenLavado o : ordenes) {
                if (o.getCliente().getRut().equals(cliente.getRut())) {
                    o.setCliente(cliente);
                }
            }
        }
    }

    public void actualizarEstado(OrdenLavado orden, String nuevoEstado) throws SQLException {
        if (!ordenDAO.updateEstado(orden.getCodigo(), nuevoEstado)) {
            throw new SQLException("No se actualizó ninguna fila: la orden " + orden.getCodigo() + " ya no existe.");
        }
        orden.setEstado(nuevoEstado);
    }

    public void eliminar(OrdenLavado orden) throws SQLException {
        if (!ordenDAO.deleteByID(orden.getCodigo())) {
            throw new SQLException("No se eliminó ninguna fila: la orden " + orden.getCodigo() + " ya no existe.");
        }
        ordenes.remove(orden);
    }

    public boolean existeCodigo(String codigo) {
        for (OrdenLavado o : ordenes) {
            if (o.getCodigo().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    public int contarOrdenesDeCliente(String rut) {
        int total = 0;
        for (OrdenLavado o : ordenes) {
            if (o.getCliente().getRut().equals(rut)) {
                total++;
            }
        }
        return total;
    }

    public int contarOrdenesActivas(boolean esExpress) {
        int total = 0;
        for (OrdenLavado o : ordenes) {
            boolean mismoTipo = (o instanceof LavadoExpress) == esExpress;
            if (mismoTipo && !o.getEstado().equals(OrdenLavado.ESTADO_ENTREGADO)) {
                total++;
            }
        }
        return total;
    }
}
