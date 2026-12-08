package cl.duoc.turbowash.model;

public class LavadoFull extends OrdenLavado implements IEstimable {

    public static final String[] OPCIONES_SANITIZADO = {"Sí", "No"};

    // Regla R3: máximo de órdenes activas (distintas de Entregado)
    public static final int CAPACIDAD_MAXIMA = 3;

    private int cantidadAsientos;
    private String sanitizado;

    public LavadoFull(String codigo, String patente, String tipoVehiculo, Cliente cliente,
                      int cantidadAsientos, String sanitizado) {
        super(codigo, patente, tipoVehiculo, cliente);
        setCantidadAsientos(cantidadAsientos);
        setSanitizado(sanitizado);
    }

    @Override
    public int calcularPrecioTotal() {
        int costoSanitizado = 0;
        if (sanitizado.equals("Sí")) {
            costoSanitizado = 4000;
        }
        return 20000 + calcularRecargoVehiculo() + (cantidadAsientos * 1000) + costoSanitizado;
    }

    @Override
    public int calcularMinutosEstimados() {
        return 60 + (cantidadAsientos * 5);
    }

    public int getCantidadAsientos() {
        return cantidadAsientos;
    }

    public void setCantidadAsientos(int cantidadAsientos) {
        if (cantidadAsientos < 2 || cantidadAsientos > 8) {
            throw new IllegalArgumentException("Cantidad de asientos: debe ser un número entero entre 2 y 8.");
        }
        this.cantidadAsientos = cantidadAsientos;
    }

    public String getSanitizado() {
        return sanitizado;
    }

    public void setSanitizado(String sanitizado) {
        if (!contiene(OPCIONES_SANITIZADO, sanitizado)) {
            throw new IllegalArgumentException("Sanitizado: debe ser Sí o No.");
        }
        this.sanitizado = sanitizado;
    }
}
