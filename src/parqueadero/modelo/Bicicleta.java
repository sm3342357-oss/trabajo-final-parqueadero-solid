package parqueadero.modelo;

public class Bicicleta extends Vehiculo {

    private String codigoFicha;

    public Bicicleta(String codigoFicha) {
        super(null, "BICICLETA");
        this.codigoFicha = codigoFicha;
    }

    @Override
    public String getIdentificador() {
        return codigoFicha;
    }

    public String getCodigoFicha() {
        return codigoFicha;
    }

    @Override
    public int cuposPermitidos() {
        return 5;
    }

    @Override
    public double tarifaPorHora() {
        return 500;
    }

    @Override
    public String etiquetaReporte() {
        return "Bicicletas";
    }
}
