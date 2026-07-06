package org.ups.citasalud.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.ups.citasalud.application.port.out.PacienteRepositoryPort;
import org.ups.citasalud.domain.model.Paciente;
import org.ups.citasalud.infrastructure.persistence.entity.PacienteJpaEntity;
import org.ups.citasalud.infrastructure.persistence.repository.PacienteJpaRepository;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PacienteRepositoryAdapter implements PacienteRepositoryPort {

    private final PacienteJpaRepository repository;

    @Override
    public Optional<Paciente> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private Paciente toDomain(PacienteJpaEntity e) {
        return new Paciente(e.getId(), e.getNombre(), e.getApellido(),
                e.getTelefonoWhatsApp(), e.getEmail(), e.getNumeroDocumento());
    }
}
