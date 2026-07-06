package org.ups.citasalud.domain.exception;

import java.util.UUID;

public class CitaNotFoundException extends RuntimeException {

    private final UUID citaId;

    public CitaNotFoundException(UUID citaId) {
        super("Cita no encontrada: " + citaId);
        this.citaId = citaId;
    }

    public UUID getCitaId() {
        return citaId;
    }
}
