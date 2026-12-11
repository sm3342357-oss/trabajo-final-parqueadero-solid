package parqueadero.servicio;

/**
 * Acumula los totales cobrados por medio de pago y calcula el cierre de caja.
 */
public class Caja {

    private double totalEfectivo = 0;
    private double totalTarjeta = 0;
    private double totalNequi = 0;
    private int consecutivoNequi = 1000;

    /**
     * Registra un pago y devuelve su monto (con recargo si aplica) y referencia.
     * Devuelve null si el medio de pago no es valido.
     */
    public Pago pagar(String medioPago, double valor) {
        switch (medioPago) {
            case "EFECTIVO":
                totalEfectivo = totalEfectivo + valor;
                return new Pago(valor, "");
            case "TARJETA":
                double conRecargo = valor + (valor * 0.03);
                totalTarjeta = totalTarjeta + conRecargo;
                return new Pago(conRecargo, "");
            case "NEQUI":
                consecutivoNequi++;
                totalNequi = totalNequi + valor;
                return new Pago(valor, "NEQUI-" + consecutivoNequi);
            default:
                return null;
        }
    }

    public double getTotalEfectivo() {
        return totalEfectivo;
    }

    public double getTotalTarjeta() {
        return totalTarjeta;
    }

    public double getTotalNequi() {
        return totalNequi;
    }

    public void reiniciar() {
        totalEfectivo = 0;
        totalTarjeta = 0;
        totalNequi = 0;
    }
}
