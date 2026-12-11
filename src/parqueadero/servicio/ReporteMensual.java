package parqueadero.servicio;

import parqueadero.modelo.Registro;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.tiquete.ImpresorTiquetes;

/**
 * Contabiliza los registros del periodo y genera el reporte mensual.
 */
public class ReporteMensual {

    private RepositorioMemoria repositorio;
    private ImpresorTiquetes impresor;

    public ReporteMensual(RepositorioMemoria repositorio, ImpresorTiquetes impresor) {
        this.repositorio = repositorio;
        this.impresor = impresor;
    }

    public void generar() {
        int carros = 0;
        int motos = 0;
        int bicicletas = 0;
        double ingresos = 0;
        for (Registro r : repositorio.listar()) {
            if (r.tipo.equals("CARRO")) {
                carros++;
            } else if (r.tipo.equals("MOTO")) {
                motos++;
            } else if (r.tipo.equals("BICICLETA")) {
                bicicletas++;
            }
            if (!r.activo) {
                ingresos = ingresos + r.valor;
            }
        }
        impresor.imprimirReporte(carros, motos, bicicletas, ingresos);
        System.out.println();
    }
}
