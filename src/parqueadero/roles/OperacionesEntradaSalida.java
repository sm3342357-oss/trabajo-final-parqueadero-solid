package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.MedioPago;

/** Operaciones que puede realizar un taquillero. */
public interface OperacionesEntradaSalida {

    void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora);

    void registrarSalida(String identificador, LocalDateTime hora, MedioPago medio);
}
