package org.ups.citasalud.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.ups.citasalud.application.port.out.MedicoRepositoryPort;
import org.ups.citasalud.domain.model.Especialidad;
import org.ups.citasalud.domain.model.Medico;
import org.ups.citasalud.infrastructure.persistence.entity.MedicoJpaEntity;
import org.ups.citasalud.infrastructure.persistence.repository.MedicoJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MedicoRepositoryAdapter implements MedicoRepositoryPort {

    private final MedicoJpaRepository repository;

    @Override
    public Optional<Medico> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Medico> findByEspecialidadAndNombre(String especialidad, String nombre) {
        return repository.findByEspecialidadAndNombre(especialidad, nombre)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private Medico toDomain(MedicoJpaEntity e) {
        return new Medico(e.getId(), e.getNombre(), e.getApellido(),
                Especialidad.valueOf(e.getEspecialidad()), e.isActivo());
    }
}
