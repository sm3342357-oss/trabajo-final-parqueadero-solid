package parqueadero.tiquete;

import java.util.Locale;

import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;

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
        System.out.println("Vehiculo: " + registro.tipo + " " + registro.identificador);
        System.out.println("Cliente:  " + registro.cliente.getNombre());
        System.out.println("Entrada:  " + registro.horaEntrada.toLocalTime());
        System.out.println("==============================");
    }

    public void imprimirSalida(Registro registro, long horas, String referencia) {
        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE SALIDA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.tipo + " " + registro.identificador);
        System.out.println("Cliente:  " + registro.cliente.getNombre());
        System.out.println("Entrada:  " + registro.horaEntrada.toLocalTime());
        System.out.println("Salida:   " + registro.horaSalida.toLocalTime());
        System.out.println("Tiempo:   " + horas + " h");
        if (registro.cliente instanceof ClienteMensualidad) {
            System.out.println("Valor:    Mensualidad");
        } else {
            System.out.println("Valor:    " + dinero(registro.valor));
        }
        System.out.println("Pago:     " + registro.medioPago);
        if (!referencia.equals("")) {
            System.out.println("Ref.:     " + referencia);
        }
        System.out.println("==============================");
    }

    public void imprimirCierreCaja(double efectivo, double tarjeta, double nequi) {
        System.out.println("======= CIERRE DE CAJA =======");
        System.out.println("Efectivo: " + dinero(efectivo));
        System.out.println("Tarjeta:  " + dinero(tarjeta));
        System.out.println("Nequi:    " + dinero(nequi));
        System.out.println("Total:    " + dinero(efectivo + tarjeta + nequi));
        System.out.println("==============================");
    }

    public void imprimirReporte(int carros, int motos, int bicicletas, double ingresos) {
        System.out.println("====== REPORTE MENSUAL =======");
        System.out.println("Carros:     " + carros);
        System.out.println("Motos:      " + motos);
        System.out.println("Bicicletas: " + bicicletas);
        System.out.println("Ingresos:   " + dinero(ingresos));
        System.out.println("==============================");
    }
}
