package org.ups.citasalud.domain.exception;

import java.util.UUID;

public class FranjaNoDisponibleException extends RuntimeException {

    private final UUID disponibilidadId;

    public FranjaNoDisponibleException(UUID disponibilidadId) {
        super("La franja horaria " + disponibilidadId + " ya no está disponible.");
        this.disponibilidadId = disponibilidadId;
    }

    public UUID getDisponibilidadId() {
        return disponibilidadId;
    }
}
