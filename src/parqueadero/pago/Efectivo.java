package parqueadero.pago;

public class Efectivo implements MedioPago {

    @Override
    public String nombre() {
        return "Efectivo";
    }

    @Override
    public String clave() {
        return "EFECTIVO";
    }

    @Override
    public double monto(double valor) {
        return valor;
    }

    @Override
    public String referencia() {
        return "";
    }
}
