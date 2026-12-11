package parqueadero.modelo;

/**
 * Cliente con plan prepagado: no paga por evento (su beneficio anula el valor)
 * y el tiquete lo muestra como "Mensualidad".
 */
public class ClienteMensualidad extends Cliente {

    public ClienteMensualidad(String nombre, String correo) {
        super(nombre, correo, false);
    }

    @Override
    public void pagar(double valor) {
        // La mensualidad ya esta pagada: no acumula valor por evento.
    }

    @Override
    public double aplicarBeneficio(double valor) {
        return 0;
    }

    @Override
    public String etiquetaValor(double valor) {
        return "Mensualidad";
    }
}
