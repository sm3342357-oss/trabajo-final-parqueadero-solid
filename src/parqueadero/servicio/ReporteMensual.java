package parqueadero.servicio;

import java.util.LinkedHashMap;
import java.util.Map;

import parqueadero.modelo.Registro;
import parqueadero.repositorio.RepositorioRegistro;
import parqueadero.tiquete.ImpresorTiquetes;

/**
 * Contabiliza los registros del periodo y genera el reporte mensual.
 * Los conteos se agregan por la etiqueta que cada vehiculo aporta,
 * por lo que un tipo nuevo aparece en el reporte sin modificar esta clase.
 */
public class ReporteMensual {

    private RepositorioRegistro repositorio;
    private ImpresorTiquetes impresor;

    public ReporteMensual(RepositorioRegistro repositorio, ImpresorTiquetes impresor) {
        this.repositorio = repositorio;
        this.impresor = impresor;
    }

    public void generar() {
        Map<String, Integer> conteos = new LinkedHashMap<>();
        double ingresos = 0;
        for (Registro r : repositorio.listar()) {
            conteos.merge(r.vehiculo.etiquetaReporte(), 1, Integer::sum);
            if (!r.activo) {
                ingresos = ingresos + r.valor;
            }
        }
        impresor.imprimirReporte(conteos, ingresos);
        System.out.println();
    }
}
