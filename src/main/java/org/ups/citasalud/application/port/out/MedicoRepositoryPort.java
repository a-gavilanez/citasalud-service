package org.ups.citasalud.application.port.out;

import org.ups.citasalud.domain.model.Medico;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicoRepositoryPort {
    Optional<Medico> findById(UUID id);
    List<Medico> findByEspecialidadAndNombre(String especialidad, String nombre);
}
