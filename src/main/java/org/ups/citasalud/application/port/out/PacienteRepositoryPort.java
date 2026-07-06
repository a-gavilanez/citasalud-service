package org.ups.citasalud.application.port.out;

import org.ups.citasalud.domain.model.Paciente;

import java.util.Optional;
import java.util.UUID;

public interface PacienteRepositoryPort {
    Optional<Paciente> findById(UUID id);
}
