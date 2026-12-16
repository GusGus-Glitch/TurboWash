package cl.duoc.turbowash.controller;

import cl.duoc.turbowash.model.Cliente;
import cl.duoc.turbowash.model.LavadoExpress;
import cl.duoc.turbowash.model.LavadoFull;
import cl.duoc.turbowash.model.OrdenLavado;
import cl.duoc.turbowash.repository.OrdenLavadoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class MainViewController {

    private static final String SERVICIO_EXPRESS = "Lavado Express";
    private static final String SERVICIO_FULL = "Lavado Full";

    private static final int MAX_ORDENES_POR_CLIENTE = 4;
    private static final int ORDENES_PARA_DESCUENTO = 3;

    private final OrdenLavadoRepository ordenRepository;

    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    @FXML
    private ComboBox<String> cbServicio;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtPatente;
    @FXML
    private ComboBox<String> cbVehiculo;

    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;

    @FXML
    private TitledPane paneExpress;
    @FXML
    private ComboBox<String> cbCera;
    @FXML
    private TextField txtSuciedad;

    @FXML
    private TitledPane paneFull;
    @FXML
    private TextField txtAsientos;
    @FXML
    private ComboBox<String> cbSanitizado;

    @FXML
    private TableView<OrdenLavado> tabla;
    @FXML
    private TableColumn<OrdenLavado, String> colCodigo;
    @FXML
    private TableColumn<OrdenLavado, String> colPatente;
    @FXML
    private TableColumn<OrdenLavado, String> colVehiculo;
    @FXML
    private TableColumn<OrdenLavado, String> colServicio;
    @FXML
    private TableColumn<OrdenLavado, String> colCliente;
    @FXML
    private TableColumn<OrdenLavado, String> colEstado;
    @FXML
    private TableColumn<OrdenLavado, String> colMinutos;
    @FXML
    private TableColumn<OrdenLavado, String> colPrecio;

    @FXML
    private Label lblMensaje;

    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnAvanzar;
    @FXML
    private Button btnEliminar;

    private final ObservableList<OrdenLavado> ordenes;
    private final FilteredList<OrdenLavado> filtradas;
    private OrdenLavado ordenEnEdicion;

    public MainViewController(OrdenLavadoRepository ordenRepository) {
        this.ordenRepository = ordenRepository;
        this.ordenes = ordenRepository.getOrdenes();
        this.filtradas = new FilteredList<>(ordenes, o -> true);
    }

    @FXML
    public void initialize() {
        cbServicio.getItems().addAll(SERVICIO_EXPRESS, SERVICIO_FULL);
        cbVehiculo.getItems().addAll(OrdenLavado.TIPOS_VEHICULO);
        cbCera.getItems().addAll(LavadoExpress.TIPOS_CERA);
        cbSanitizado.getItems().addAll(LavadoFull.OPCIONES_SANITIZADO);

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colPatente.setCellValueFactory(new PropertyValueFactory<>("patente"));
        colVehiculo.setCellValueFactory(new PropertyValueFactory<>("tipoVehiculo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colServicio.setCellValueFactory(cell -> new SimpleStringProperty(nombreServicio(cell.getValue())));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCliente().getNombre() + " (" + cell.getValue().getCliente().getRut() + ")"
        ));
        colMinutos.setCellValueFactory(cell -> new SimpleStringProperty(
                String.valueOf(cell.getValue().calcularMinutosEstimados())
        ));
        colPrecio.setCellValueFactory(cell -> new SimpleStringProperty(
                formatoMoneda.format(calcularPrecioFinal(cell.getValue()))
        ));

        tabla.setItems(filtradas);

        paneExpress.setDisable(true);
        paneFull.setDisable(true);
        btnCancelar.setDisable(true);

        try {
            ordenRepository.cargar();
        } catch (SQLException e) {
            mostrarError("Error al leer la base de datos: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError("Hay datos inválidos en la base de datos: " + e.getMessage());
        }
    }

    @FXML
    public void cambiarServicio() {
        String servicio = cbServicio.getValue();
        paneExpress.setDisable(!SERVICIO_EXPRESS.equals(servicio));
        paneFull.setDisable(!SERVICIO_FULL.equals(servicio));
    }
    
    @FXML
    public void buscar() {
        String criterio = txtBuscar.getText().trim().toLowerCase();
        filtradas.setPredicate(orden ->
                orden.getCodigo().toLowerCase().contains(criterio)
                || orden.getCliente().getRut().toLowerCase().contains(criterio)
                || orden.getCliente().getNombre().toLowerCase().contains(criterio));
    }

    @FXML
    public void registrar() {
        boolean editando = ordenEnEdicion != null;

        String servicio = cbServicio.getValue();
        if (servicio == null) {
            mostrarError("Servicio: debe seleccionar Lavado Express o Lavado Full.");
            return;
        }
        boolean esExpress = servicio.equals(SERVICIO_EXPRESS);

        String codigo = txtCodigo.getText().trim();
        if (!codigo.matches("LAV-\\d{3}")) {
            mostrarError("Código: debe tener el formato LAV-000 (por ejemplo LAV-001).");
            return;
        }
        if (!editando) {
            for (OrdenLavado o : ordenes) {
                if (o.getCodigo().equals(codigo)) {
                    mostrarError("Código: ya existe una orden con el código " + codigo + ".");
                    return;
                }
            }
        }

        String patente = txtPatente.getText().trim();
        if (patente.length() != 6) {
            mostrarError("Patente: debe tener exactamente 6 caracteres (por ejemplo ABCD12).");
            return;
        }

        String vehiculo = cbVehiculo.getValue();
        if (vehiculo == null) {
            mostrarError("Tipo de vehículo: debe seleccionar Auto, SUV o Camioneta.");
            return;
        }

        String rut = txtRut.getText().trim().toUpperCase();
        if (!rut.matches("\\d{7,8}-[0-9K]")) {
            mostrarError("RUT: debe tener entre 9 y 10 caracteres con guion (por ejemplo 12345678-9).");
            return;
        }
        String nombre = txtNombre.getText().trim();
        if (nombre.length() < 3 || nombre.length() > 40) {
            mostrarError("Nombre: debe tener entre 3 y 40 caracteres.");
            return;
        }
        String telefono = txtTelefono.getText().trim();
        if (!telefono.matches("\\d{9}")) {
            mostrarError("Teléfono: debe tener exactamente 9 dígitos.");
            return;
        }

        String tipoCera = null;
        int nivelSuciedad = 0;
        int cantidadAsientos = 0;
        String sanitizado = null;

        if (esExpress) {
            tipoCera = cbCera.getValue();
            if (tipoCera == null) {
                mostrarError("Tipo de cera: debe seleccionar Sin Cera, Cera Normal o Cera Premium.");
                return;
            }
            try {
                nivelSuciedad = Integer.parseInt(txtSuciedad.getText().trim());
            } catch (NumberFormatException e) {
                mostrarError("Nivel de suciedad: debe ser un número entero entre 1 y 5.");
                return;
            }
            if (nivelSuciedad < 1 || nivelSuciedad > 5) {
                mostrarError("Nivel de suciedad: debe ser un número entero entre 1 y 5.");
                return;
            }
        } else {
            try {
                cantidadAsientos = Integer.parseInt(txtAsientos.getText().trim());
            } catch (NumberFormatException e) {
                mostrarError("Cantidad de asientos: debe ser un número entero entre 2 y 8.");
                return;
            }
            if (cantidadAsientos < 2 || cantidadAsientos > 8) {
                mostrarError("Cantidad de asientos: debe ser un número entero entre 2 y 8.");
                return;
            }
            sanitizado = cbSanitizado.getValue();
            if (sanitizado == null) {
                mostrarError("Sanitizado: debe seleccionar Sí o No.");
                return;
            }
        }

        boolean cambiaDeCliente = !editando || !rut.equals(ordenEnEdicion.getCliente().getRut());
        if (cambiaDeCliente && contarOrdenesDeCliente(rut) >= MAX_ORDENES_POR_CLIENTE) {
            mostrarError("Cliente: ya tiene " + MAX_ORDENES_POR_CLIENTE
                    + " órdenes registradas, que es el máximo permitido.");
            return;
        }

        if (!editando) {
            int capacidad = LavadoFull.CAPACIDAD_MAXIMA;
            if (esExpress) {
                capacidad = LavadoExpress.CAPACIDAD_MAXIMA;
            }
            int activas = contarOrdenesActivas(esExpress);
            if (activas >= capacidad) {
                mostrarError("Capacidad: ya hay " + activas + " órdenes activas de " + servicio
                        + " (máximo " + capacidad + ", sin contar las Entregadas).");
                return;
            }
        }

        OrdenLavado nueva;
        try {
            Cliente cliente = new Cliente(rut, nombre, telefono);
            if (esExpress) {
                nueva = new LavadoExpress(codigo, patente, vehiculo, cliente, tipoCera, nivelSuciedad);
            } else {
                nueva = new LavadoFull(codigo, patente, vehiculo, cliente, cantidadAsientos, sanitizado);
            }

            if (editando) {
                nueva.setEstado(ordenEnEdicion.getEstado());
                ordenRepository.actualizar(ordenEnEdicion, nueva);
            } else {
                ordenRepository.registrar(nueva);
            }
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        } catch (SQLException e) {
            mostrarError("Error al guardar en la base de datos: " + e.getMessage());
            return;
        }

        tabla.refresh();

        if (editando) {
            mostrarExito(nueva.getCodigo() + " actualizada correctamente.");
            limpiarFormulario();
            return;
        }

        String mensaje = nueva.getCodigo() + " (" + servicio + ") registrada correctamente. Precio: "
                + formatoMoneda.format(calcularPrecioFinal(nueva))
                + " - Tiempo estimado: " + nueva.calcularMinutosEstimados() + " min.";
        if (contarOrdenesDeCliente(rut) >= ORDENES_PARA_DESCUENTO) {
            mensaje = mensaje + " Incluye 10% de descuento.";
        }
        mostrarExito(mensaje);
        limpiarFormulario();
    }

    @FXML
    public void editar() {
        OrdenLavado seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar una orden de la tabla para editarla.");
            return;
        }

        limpiarFormulario();
        ordenEnEdicion = seleccionada;

        cbServicio.setValue(nombreServicio(seleccionada));
        cambiarServicio();
        txtCodigo.setText(seleccionada.getCodigo());
        txtPatente.setText(seleccionada.getPatente());
        cbVehiculo.setValue(seleccionada.getTipoVehiculo());
        txtRut.setText(seleccionada.getCliente().getRut());
        txtNombre.setText(seleccionada.getCliente().getNombre());
        txtTelefono.setText(seleccionada.getCliente().getTelefono());

        if (seleccionada instanceof LavadoExpress) {
            LavadoExpress express = (LavadoExpress) seleccionada;
            cbCera.setValue(express.getTipoCera());
            txtSuciedad.setText(String.valueOf(express.getNivelSuciedad()));
        } else {
            LavadoFull full = (LavadoFull) seleccionada;
            txtAsientos.setText(String.valueOf(full.getCantidadAsientos()));
            cbSanitizado.setValue(full.getSanitizado());
        }

        cbServicio.setDisable(true);
        txtCodigo.setDisable(true);
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarExito("Editando " + seleccionada.getCodigo() + ". Modifique los datos y pulse Guardar cambios.");
    }

    @FXML
    public void cancelarEdicion() {
        limpiarFormulario();
        mostrarExito("Edición cancelada.");
    }

    @FXML
    public void avanzarEstado() {
        OrdenLavado seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar una orden de la tabla para avanzar su estado.");
            return;
        }

        String actual = seleccionada.getEstado();
        if (actual.equals(OrdenLavado.ESTADO_ENTREGADO)) {
            mostrarError(seleccionada.getCodigo() + " ya fue entregada, no se puede avanzar más.");
            return;
        }
        String siguiente = OrdenLavado.ESTADO_EN_LAVADO;
        if (actual.equals(OrdenLavado.ESTADO_EN_LAVADO)) {
            siguiente = OrdenLavado.ESTADO_ENTREGADO;
        }

        try {
            ordenRepository.actualizarEstado(seleccionada, siguiente);
        } catch (SQLException e) {
            mostrarError("Error al actualizar en la base de datos: " + e.getMessage());
            return;
        }

        tabla.refresh();
        mostrarExito(seleccionada.getCodigo() + ": estado cambiado a " + siguiente + ".");
    }

    @FXML
    public void eliminar() {
        OrdenLavado seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar una orden de la tabla para eliminarla.");
            return;
        }

        try {
            ordenRepository.eliminar(seleccionada);
        } catch (SQLException e) {
            mostrarError("Error al eliminar en la base de datos: " + e.getMessage());
            return;
        }

        if (seleccionada == ordenEnEdicion) {
            limpiarFormulario();
        }

        tabla.refresh();
        mostrarExito(seleccionada.getCodigo() + " eliminada correctamente.");
    }

    private int calcularPrecioFinal(OrdenLavado orden) {
        int precio = orden.calcularPrecioTotal();
        if (contarOrdenesDeCliente(orden.getCliente().getRut()) >= ORDENES_PARA_DESCUENTO) {
            precio = (int) Math.round(precio * 0.9);
        }
        return precio;
    }

    private int contarOrdenesDeCliente(String rut) {
        int total = 0;
        for (OrdenLavado o : ordenes) {
            if (o.getCliente().getRut().equals(rut)) {
                total++;
            }
        }
        return total;
    }
    
    private int contarOrdenesActivas(boolean esExpress) {
        int total = 0;
        for (OrdenLavado o : ordenes) {
            boolean mismoTipo = (o instanceof LavadoExpress) == esExpress;
            if (mismoTipo && !o.getEstado().equals(OrdenLavado.ESTADO_ENTREGADO)) {
                total++;
            }
        }
        return total;
    }

    private String nombreServicio(OrdenLavado orden) {
        if (orden instanceof LavadoExpress) {
            return SERVICIO_EXPRESS;
        }
        return SERVICIO_FULL;
    }

    private void limpiarFormulario() {
        cbServicio.setValue(null);
        txtCodigo.clear();
        txtPatente.clear();
        cbVehiculo.setValue(null);
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        cbCera.setValue(null);
        txtSuciedad.clear();
        txtAsientos.clear();
        cbSanitizado.setValue(null);
        paneExpress.setDisable(true);
        paneFull.setDisable(true);

        ordenEnEdicion = null;
        cbServicio.setDisable(false);
        txtCodigo.setDisable(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #1b7a2b; -fx-font-weight: bold;");
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;");
    }
}
