package parqueadero.modelo;

public class Carro extends Vehiculo {

    public Carro(String placa) {
        super(placa, "CARRO");
    }

    @Override
    public int cuposPermitidos() {
        return 2;
    }

    @Override
    public double tarifaPorHora() {
        return 4000;
    }

    @Override
    public String etiquetaReporte() {
        return "Carros";
    }
}
