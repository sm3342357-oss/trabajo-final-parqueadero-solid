package parqueadero.pago;

public class Tarjeta implements MedioPago {

    @Override
    public String nombre() {
        return "Tarjeta";
    }

    @Override
    public String clave() {
        return "TARJETA";
    }

    @Override
    public double monto(double valor) {
        return valor + (valor * 0.03);
    }

    @Override
    public String referencia() {
        return "";
    }
}
