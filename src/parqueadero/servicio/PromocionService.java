package parqueadero.servicio;

import parqueadero.modelo.Registro;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.repositorio.RepositorioMemoria;

/**
 * Envio de correos promocionales a los clientes.
 */
public class PromocionService {

    private RepositorioMemoria repositorio;
    private NotificadorCorreo notificador;

    public PromocionService(RepositorioMemoria repositorio, NotificadorCorreo notificador) {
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
