package org.ups.citasalud.application.port.out;

public interface NotificacionPort {
    void enviar(String telefonoDestinatario, String mensaje);
}
