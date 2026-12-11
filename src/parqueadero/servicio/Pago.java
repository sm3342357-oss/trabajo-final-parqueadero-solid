package parqueadero.servicio;

/**
 * Resultado de un pago: monto efectivamente cobrado y su referencia.
 */
public record Pago(double monto, String referencia) {
}
