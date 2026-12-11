package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.NotificadorCorreo;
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
    private Caja caja = new Caja();
    private ReporteMensual reporte = new ReporteMensual(repositorio, impresor);
    private PromocionService promociones = new PromocionService(repositorio, notificador);

    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        String identificador;
        if (vehiculo instanceof Bicicleta) {
            identificador = ((Bicicleta) vehiculo).getCodigoFicha();
        } else {
            identificador = vehiculo.getPlaca();
        }

        int cupos;
        switch (vehiculo.getTipo()) {
            case "CARRO":
                cupos = 2;
                break;
            case "MOTO":
                cupos = 3;
                break;
            case "BICICLETA":
                cupos = 5;
                break;
            default:
                System.out.println("Tipo de vehiculo no soportado: " + vehiculo.getTipo());
                return;
        }

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= cupos) {
            System.out.println("No hay cupo para " + vehiculo.getTipo() + " (" + identificador + ")");
            System.out.println();
            return;
        }

        Registro registro = new Registro();
        registro.identificador = identificador;
        registro.tipo = vehiculo.getTipo();
        registro.cliente = cliente;
        registro.horaEntrada = hora;
        registro.activo = true;
        repositorio.guardar(registro);

        impresor.imprimirEntrada(registro);
        System.out.println();
    }

    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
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

        double valor;
        if (registro.tipo.equals("CARRO")) {
            valor = horas * 4000;
        } else if (registro.tipo.equals("MOTO")) {
            valor = horas * 2000;
        } else if (registro.tipo.equals("BICICLETA")) {
            valor = horas * 500;
        } else {
            valor = 0;
        }

        if (registro.cliente.isEstudiante()) {
            valor = valor - (valor * 0.10);
        }

        if (registro.cliente instanceof ClienteMensualidad) {
            valor = 0;
        }

        Pago pago = caja.pagar(medioPago, valor);
        if (pago == null) {
            System.out.println("Medio de pago no valido: " + medioPago);
            System.out.println();
            return;
        }
        valor = pago.monto();
        String referencia = pago.referencia();

        if (!(registro.cliente instanceof ClienteMensualidad)) {
            registro.cliente.pagar(valor);
        }

        registro.horaSalida = hora;
        registro.valor = valor;
        registro.medioPago = medioPago;
        registro.activo = false;

        impresor.imprimirSalida(registro, horas, referencia);

        if (registro.cliente.getCorreo() != null) {
            notificador.enviar(registro.cliente.getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.identificador + " salio a las " + hora.toLocalTime() + ".");
        }
        System.out.println();
    }

    public void cerrarCaja() {
        impresor.imprimirCierreCaja(caja.getTotalEfectivo(), caja.getTotalTarjeta(), caja.getTotalNequi());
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
