package parqueadero.servicio;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import parqueadero.pago.MedioPago;

/**
 * Acumula los totales cobrados por medio de pago y calcula el cierre de caja.
 * Los medios se registran en el orden en que se muestran en el cierre.
 */
public class Caja {

    private final Map<MedioPago, Double> totales = new LinkedHashMap<>();

    public Caja(List<MedioPago> medios) {
        for (MedioPago medio : medios) {
            totales.put(medio, 0.0);
        }
    }

    public void acumular(MedioPago medio, double monto) {
        totales.merge(medio, monto, Double::sum);
    }

    public Map<MedioPago, Double> getTotales() {
        return totales;
    }

    public double getTotal() {
        double total = 0;
        for (double valor : totales.values()) {
            total = total + valor;
        }
        return total;
    }

    public void reiniciar() {
        for (MedioPago medio : totales.keySet()) {
            totales.put(medio, 0.0);
        }
    }
}
