package org.ups.citasalud.infrastructure.notification;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.ups.citasalud.application.port.out.NotificacionPort;

@Slf4j
@Component
@ConditionalOnProperty(name = "notification.provider", havingValue = "twilio", matchIfMissing = true)
public class TwilioWhatsAppAdapter implements NotificacionPort {

    private final String accountSid;
    private final String authToken;
    private final String fromNumber;

    public TwilioWhatsAppAdapter(
            @Value("${twilio.account-sid}") String accountSid,
            @Value("${twilio.auth-token}") String authToken,
            @Value("${twilio.whatsapp-from}") String fromNumber) {
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.fromNumber = fromNumber;
    }

    @Override
    public void enviar(String telefonoDestinatario, String mensaje) {
        Twilio.init(accountSid, authToken);
        Message.creator(
                new PhoneNumber("whatsapp:" + telefonoDestinatario),
                new PhoneNumber(fromNumber),
                mensaje
        ).create();
        log.info("WhatsApp enviado a {}", telefonoDestinatario);
    }
}
