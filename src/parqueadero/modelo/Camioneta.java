package parqueadero.modelo;

public class Camioneta extends Vehiculo {

    public Camioneta(String placa) {
        super(placa, "CAMIONETA");
    }

    @Override
    public int cuposPermitidos() {
        return 1;
    }

    @Override
    public double tarifaPorHora() {
        return 5000;
    }

    @Override
    public String etiquetaReporte() {
        return "Camionetas";
    }
}
