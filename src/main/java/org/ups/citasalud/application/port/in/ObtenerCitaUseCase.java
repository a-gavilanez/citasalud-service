package org.ups.citasalud.application.port.in;

import org.ups.citasalud.domain.model.Cita;

import java.util.UUID;

public interface ObtenerCitaUseCase {
    Cita obtener(UUID citaId);
}
