package parqueadero.pago;

public class Nequi implements MedioPago {

    private int consecutivo = 1000;

    @Override
    public String nombre() {
        return "Nequi";
    }

    @Override
    public String clave() {
        return "NEQUI";
    }

    @Override
    public double monto(double valor) {
        return valor;
    }

    @Override
    public String referencia() {
        consecutivo++;
        return "NEQUI-" + consecutivo;
    }
}
