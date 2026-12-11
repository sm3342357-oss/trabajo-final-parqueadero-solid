package parqueadero.tiquete;

import java.util.Locale;
import java.util.Map;

import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;
import parqueadero.pago.MedioPago;
import parqueadero.servicio.Caja;

/**
 * Impresion de tiquetes y reportes en consola.
 * Su unica responsabilidad es formatear y mostrar la salida.
 */
public class ImpresorTiquetes {

    private static String dinero(double valor) {
        return String.format(Locale.ROOT, "$%,.0f", valor).replace(',', '.');
    }

    public void imprimirEntrada(Registro registro) {
        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE ENTRADA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.vehiculo.getTipo() + " " + registro.identificador);
        System.out.println("Cliente:  " + registro.cliente.getNombre());
        System.out.println("Entrada:  " + registro.horaEntrada.toLocalTime());
        System.out.println("==============================");
    }

    public void imprimirSalida(Registro registro, long horas, String referencia) {
        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE SALIDA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.vehiculo.getTipo() + " " + registro.identificador);
        System.out.println("Cliente:  " + registro.cliente.getNombre());
        System.out.println("Entrada:  " + registro.horaEntrada.toLocalTime());
        System.out.println("Salida:   " + registro.horaSalida.toLocalTime());
        System.out.println("Tiempo:   " + horas + " h");
        if (registro.cliente instanceof ClienteMensualidad) {
            System.out.println("Valor:    Mensualidad");
        } else {
            System.out.println("Valor:    " + dinero(registro.valor));
        }
        System.out.println("Pago:     " + registro.medioPago.clave());
        if (!referencia.equals("")) {
            System.out.println("Ref.:     " + referencia);
        }
        System.out.println("==============================");
    }

    public void imprimirCierreCaja(Caja caja) {
        System.out.println("======= CIERRE DE CAJA =======");
        for (Map.Entry<MedioPago, Double> entry : caja.getTotales().entrySet()) {
            System.out.println(String.format("%-9s ", entry.getKey().nombre() + ":") + dinero(entry.getValue()));
        }
        System.out.println("Total:    " + dinero(caja.getTotal()));
        System.out.println("==============================");
    }

    public void imprimirReporte(Map<String, Integer> conteos, double ingresos) {
        System.out.println("====== REPORTE MENSUAL =======");
        for (Map.Entry<String, Integer> entry : conteos.entrySet()) {
            System.out.println(String.format("%-11s ", entry.getKey() + ":") + entry.getValue());
        }
        System.out.println("Ingresos:   " + dinero(ingresos));
        System.out.println("==============================");
    }
}
