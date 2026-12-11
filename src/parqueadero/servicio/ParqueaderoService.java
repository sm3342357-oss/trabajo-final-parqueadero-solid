package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.pago.MedioPago;
import parqueadero.repositorio.RepositorioRegistro;
import parqueadero.tiquete.ImpresorTiquetes;

/**
 * Coordina la entrada y salida de vehiculos del parqueadero.
 * Todas sus dependencias se inyectan desde Main (el lugar donde se arma
 * la aplicacion): no crea instancias de las clases con las que trabaja.
 */
public class ParqueaderoService {

    private RepositorioRegistro repositorio;
    private Notificador notificador;
    private ImpresorTiquetes impresor;
    private Caja caja;
    private ReporteMensual reporte;
    private PromocionService promociones;

    public ParqueaderoService(RepositorioRegistro repositorio, Notificador notificador,
            ImpresorTiquetes impresor, Caja caja, ReporteMensual reporte, PromocionService promociones) {
        this.repositorio = repositorio;
        this.notificador = notificador;
        this.impresor = impresor;
        this.caja = caja;
        this.reporte = reporte;
        this.promociones = promociones;
    }

    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        String identificador = vehiculo.getIdentificador();

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= vehiculo.cuposPermitidos()) {
            System.out.println("No hay cupo para " + vehiculo.getTipo() + " (" + identificador + ")");
            System.out.println();
            return;
        }

        Registro registro = new Registro();
        registro.vehiculo = vehiculo;
        registro.cliente = cliente;
        registro.horaEntrada = hora;
        registro.activo = true;
        repositorio.guardar(registro);

        impresor.imprimirEntrada(registro);
        System.out.println();
    }

    public void registrarSalida(String identificador, LocalDateTime hora, MedioPago medio) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            System.out.println("No se encontro el vehiculo " + identificador);
            System.out.println();
            return;
        }

        long minutos = Duration.between(registro.horaEntrada, hora).toMinutes();
        long horas = minutos / 60;
        if (minutos % 60 != 0) {
            horas = horas + 1;
        }

        double valor = registro.vehiculo.tarifaPorHora() * horas;
        valor = registro.cliente.aplicarBeneficio(valor);

        double monto = medio.monto(valor);
        String referencia = medio.referencia();
        caja.acumular(medio, monto);
        valor = monto;

        registro.cliente.pagar(valor);

        registro.horaSalida = hora;
        registro.valor = valor;
        registro.medioPago = medio;
        registro.activo = false;

        impresor.imprimirSalida(registro, horas, referencia);

        if (registro.cliente.getCorreo() != null) {
            notificador.enviar(registro.cliente.getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.vehiculo.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        System.out.println();
    }

    public void cerrarCaja() {
        impresor.imprimirCierreCaja(caja);
        caja.reiniciar();
        System.out.println();
    }

    public void generarReporteMensual() {
        reporte.generar();
    }

    public void enviarCorreoPromocional(String mensaje) {
        promociones.enviar(mensaje);
    }
}
