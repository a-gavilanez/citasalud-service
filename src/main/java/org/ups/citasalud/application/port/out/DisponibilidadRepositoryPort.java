package org.ups.citasalud.application.port.out;

import org.ups.citasalud.domain.model.Disponibilidad;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DisponibilidadRepositoryPort {
    Optional<Disponibilidad> findById(UUID id);
    Disponibilidad save(Disponibilidad disponibilidad);
    List<Disponibilidad> findByMedicoIdAndFechaBetween(UUID medicoId, LocalDate desde, LocalDate hasta);
}
