package parqueadero.pago;

/**
 * Pago por Daviplata: sin recargo y con referencia DAVIPLATA-nnnn
 * cuyo consecutivo inicia en 2001.
 */
public class Daviplata implements MedioPago {

    private int consecutivo = 2000;

    @Override
    public String nombre() {
        return "Daviplata";
    }

    @Override
    public String clave() {
        return "DAVIPLATA";
    }

    @Override
    public double monto(double valor) {
        return valor;
    }

    @Override
    public String referencia() {
        consecutivo++;
        return "DAVIPLATA-" + consecutivo;
    }
}
