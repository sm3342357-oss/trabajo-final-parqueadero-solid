package parqueadero.modelo;

public abstract class Vehiculo {

    protected String placa;
    protected String tipo;

    public Vehiculo(String placa, String tipo) {
        this.placa = placa;
        this.tipo = tipo;
    }

    public String getPlaca() {
        return placa;
    }

    public String getTipo() {
        return tipo;
    }

    /** Identificador unico del vehiculo para el parqueadero (placa o ficha). */
    public String getIdentificador() {
        return placa;
    }

    /** Cupos disponibles en el parqueadero para este tipo de vehiculo. */
    public abstract int cuposPermitidos();

    /** Tarifa por hora o fraccion de este tipo de vehiculo. */
    public abstract double tarifaPorHora();

    /** Nombre del tipo tal como aparece en el reporte mensual (ej. "Carros"). */
    public abstract String etiquetaReporte();
}
