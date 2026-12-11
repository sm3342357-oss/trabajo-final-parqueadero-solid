package parqueadero.modelo;

public class Moto extends Vehiculo {

    public Moto(String placa) {
        super(placa, "MOTO");
    }

    @Override
    public int cuposPermitidos() {
        return 3;
    }

    @Override
    public double tarifaPorHora() {
        return 2000;
    }

    @Override
    public String etiquetaReporte() {
        return "Motos";
    }
}
