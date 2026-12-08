package cl.duoc.turbowash.model;

public abstract class OrdenLavado implements IEstimable {

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_EN_LAVADO = "En Lavado";
    public static final String ESTADO_ENTREGADO = "Entregado";
    public static final String[] ESTADOS = {ESTADO_PENDIENTE, ESTADO_EN_LAVADO, ESTADO_ENTREGADO};

    public static final String[] TIPOS_VEHICULO = {"Auto", "SUV", "Camioneta"};

    private String codigo;
    private String patente;
    private String tipoVehiculo;
    private String estado;
    private Cliente cliente;

    public OrdenLavado(String codigo, String patente, String tipoVehiculo, Cliente cliente) {
        setCodigo(codigo);
        setPatente(patente);
        setTipoVehiculo(tipoVehiculo);
        setCliente(cliente);
        // Toda orden nueva parte en el primer estado
        this.estado = ESTADO_PENDIENTE;
    }

    public abstract int calcularPrecioTotal();

    // Recargo fijo por tipo de vehículo, común a los dos tipos de lavado
    protected int calcularRecargoVehiculo() {
        if (tipoVehiculo.equals("SUV")) {
            return 3000;
        }
        if (tipoVehiculo.equals("Camioneta")) {
            return 5000;
        }
        return 0;
    }

    protected static boolean contiene(String[] opciones, String valor) {
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("LAV-\\d{3}")) {
            throw new IllegalArgumentException("Código: debe tener el formato LAV-000 (por ejemplo LAV-001).");
        }
        this.codigo = codigo.trim();
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        if (patente == null || patente.trim().length() != 6) {
            throw new IllegalArgumentException("Patente: debe tener exactamente 6 caracteres (por ejemplo ABCD12).");
        }
        this.patente = patente.trim();
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(String tipoVehiculo) {
        if (!contiene(TIPOS_VEHICULO, tipoVehiculo)) {
            throw new IllegalArgumentException("Tipo de vehículo: debe ser Auto, SUV o Camioneta.");
        }
        this.tipoVehiculo = tipoVehiculo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!contiene(ESTADOS, estado)) {
            throw new IllegalArgumentException("Estado: debe ser Pendiente, En Lavado o Entregado.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente: la orden debe estar asociada a un cliente.");
        }
        this.cliente = cliente;
    }
}
