package parqueadero.modelo;

import java.time.LocalDateTime;

import parqueadero.pago.MedioPago;

public class Registro {

    public Vehiculo vehiculo;
    public String identificador;
    public Cliente cliente;
    public LocalDateTime horaEntrada;
    public LocalDateTime horaSalida;
    public double valor;
    public MedioPago medioPago;
    public boolean activo;
}
