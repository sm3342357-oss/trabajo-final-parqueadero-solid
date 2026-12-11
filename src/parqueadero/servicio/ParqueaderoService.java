package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.pago.MedioPago;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.tiquete.ImpresorTiquetes;

/**
 * Coordina la entrada y salida de vehiculos del parqueadero.
 * La impresion, la caja, el reporte y las promociones estan delegados
 * en clases con una unica responsabilidad.
 */
public class ParqueaderoService {

    private RepositorioMemoria repositorio = new RepositorioMemoria();
    private NotificadorCorreo notificador = new NotificadorCorreo();

    private ImpresorTiquetes impresor = new ImpresorTiquetes();
    private Caja caja;
    private ReporteMensual reporte;
    private PromocionService promociones;

    public ParqueaderoService(List<MedioPago> medios) {
        this.caja = new Caja(medios);
        this.reporte = new ReporteMensual(repositorio, impresor);
        this.promociones = new PromocionService(repositorio, notificador);
    }

    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        String identificador;
        if (vehiculo instanceof Bicicleta) {
            identificador = ((Bicicleta) vehiculo).getCodigoFicha();
        } else {
            identificador = vehiculo.getPlaca();
        }

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= vehiculo.cuposPermitidos()) {
            System.out.println("No hay cupo para " + vehiculo.getTipo() + " (" + identificador + ")");
            System.out.println();
            return;
        }

        Registro registro = new Registro();
        registro.vehiculo = vehiculo;
        registro.identificador = identificador;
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

        double valor = horas * registro.vehiculo.tarifaPorHora();

        if (registro.cliente.isEstudiante()) {
            valor = valor - (valor * 0.10);
        }

        if (registro.cliente instanceof ClienteMensualidad) {
            valor = 0;
        }

        double monto = medio.monto(valor);
        String referencia = medio.referencia();
        caja.acumular(medio, monto);
        valor = monto;

        if (!(registro.cliente instanceof ClienteMensualidad)) {
            registro.cliente.pagar(valor);
        }

        registro.horaSalida = hora;
        registro.valor = valor;
        registro.medioPago = medio;
        registro.activo = false;

        impresor.imprimirSalida(registro, horas, referencia);

        if (registro.cliente.getCorreo() != null) {
            notificador.enviar(registro.cliente.getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.identificador + " salio a las " + hora.toLocalTime() + ".");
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
