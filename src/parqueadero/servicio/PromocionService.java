package parqueadero.servicio;

import parqueadero.modelo.Registro;
import parqueadero.notificacion.Notificador;
import parqueadero.repositorio.RepositorioRegistro;

/**
 * Envio de correos promocionales a los clientes.
 */
public class PromocionService {

    private RepositorioRegistro repositorio;
    private Notificador notificador;

    public PromocionService(RepositorioRegistro repositorio, Notificador notificador) {
        this.repositorio = repositorio;
        this.notificador = notificador;
    }

    public void enviar(String mensaje) {
        for (Registro r : repositorio.listar()) {
            if (r.cliente.getCorreo() != null) {
                notificador.enviar(r.cliente.getCorreo(), "Promocion", mensaje);
            }
        }
        System.out.println();
    }
}
