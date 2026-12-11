package parqueadero.roles;

/** Operaciones de reporte mensual y comunicaciones promocionales. */
public interface OperacionesReporte {

    void generarReporteMensual();

    void enviarCorreoPromocional(String mensaje);
}
