package parqueadero.pago;

/**
 * Estrategia de medio de pago: define su nombre, el recargo que aplica
 * y la referencia que genera. Agregar un medio nuevo es crear una clase
 * sin modificar las existentes.
 */
public interface MedioPago {

    /** Nombre para el cierre de caja (ej. "Efectivo"). */
    String nombre();

    /** Nombre para el tiquete de salida (ej. "EFECTIVO"). */
    String clave();

    /** Monto efectivamente a cobrar, con el recargo del medio aplicado. */
    double monto(double valor);

    /** Referencia del pago; cadena vacia si el medio no genera referencia. */
    String referencia();
}
