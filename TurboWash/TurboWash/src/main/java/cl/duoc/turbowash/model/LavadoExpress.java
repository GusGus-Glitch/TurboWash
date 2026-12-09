package cl.duoc.turbowash.model;

public class LavadoExpress extends OrdenLavado implements IEstimable {

    public static final String[] TIPOS_CERA = {"Sin Cera", "Cera Normal", "Cera Premium"};

    // Regla R3: máximo de órdenes activas (distintas de Entregado)
    public static final int CAPACIDAD_MAXIMA = 5;

    private String tipoCera;
    private int nivelSuciedad;

    public LavadoExpress(String codigo, String patente, String tipoVehiculo, Cliente cliente,
                         String tipoCera, int nivelSuciedad) {
        super(codigo, patente, tipoVehiculo, cliente);
        setTipoCera(tipoCera);
        setNivelSuciedad(nivelSuciedad);
    }

    @Override
    public int calcularPrecioTotal() {
        int costoCera = 0;
        if (tipoCera.equals("Cera Normal")) {
            costoCera = 2000;
        } else if (tipoCera.equals("Cera Premium")) {
            costoCera = 4000;
        }
        return 10000 + calcularRecargoVehiculo() + costoCera + (nivelSuciedad * 1000);
    }

    @Override
    public int calcularMinutosEstimados() {
        return 30 + (nivelSuciedad * 5);
    }

    public String getTipoCera() {
        return tipoCera;
    }

    public void setTipoCera(String tipoCera) {
        if (!contiene(TIPOS_CERA, tipoCera)) {
            throw new IllegalArgumentException("Tipo de cera: debe ser Sin Cera, Cera Normal o Cera Premium.");
        }
        this.tipoCera = tipoCera;
    }

    public int getNivelSuciedad() {
        return nivelSuciedad;
    }

    public void setNivelSuciedad(int nivelSuciedad) {
        if (nivelSuciedad < 1 || nivelSuciedad > 5) {
            throw new IllegalArgumentException("Nivel de suciedad: debe ser un número entero entre 1 y 5.");
        }
        this.nivelSuciedad = nivelSuciedad;
    }
}
