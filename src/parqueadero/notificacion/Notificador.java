package parqueadero.notificacion;

/** Abstraccion del envio de notificaciones a los clientes. */
public interface Notificador {

    void enviar(String destino, String asunto, String mensaje);
}
