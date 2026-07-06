package org.ups.citasalud.application.port.out;

import org.ups.citasalud.domain.model.Cita;

import java.util.Optional;
import java.util.UUID;

public interface CitaRepositoryPort {
    Cita save(Cita cita);
    Optional<Cita> findById(UUID id);
}
