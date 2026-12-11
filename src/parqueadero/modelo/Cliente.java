package parqueadero.modelo;

import java.util.Locale;

public class Cliente {

    protected String nombre;
    protected String correo;
    protected boolean estudiante;
    protected double totalPagado;

    public Cliente(String nombre, String correo, boolean estudiante) {
        this.nombre = nombre;
        this.correo = correo;
        this.estudiante = estudiante;
    }

    public void pagar(double valor) {
        totalPagado = totalPagado + valor;
    }

    /** Beneficio aplicado al valor a pagar (descuento por estudiante). */
    public double aplicarBeneficio(double valor) {
        if (estudiante) {
            return valor - (valor * 0.10);
        }
        return valor;
    }

    /** Forma en que se muestra el valor cobrado en el tiquete. */
    public String etiquetaValor(double valor) {
        return String.format(Locale.ROOT, "$%,.0f", valor).replace(',', '.');
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public boolean isEstudiante() {
        return estudiante;
    }

    public double getTotalPagado() {
        return totalPagado;
    }
}
