package org.ups.citasalud.infrastructure.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.ups.citasalud.application.port.out.NotificacionPort;

@Slf4j
@Component
@ConditionalOnProperty(name = "notification.provider", havingValue = "mock")
public class MockNotificacionAdapter implements NotificacionPort {

    @Override
    public void enviar(String telefonoDestinatario, String mensaje) {
        log.info("[MOCK] WhatsApp a {}: {}", telefonoDestinatario, mensaje);
    }
}
