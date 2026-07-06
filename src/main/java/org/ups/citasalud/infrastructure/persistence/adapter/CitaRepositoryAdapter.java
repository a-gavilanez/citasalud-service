package org.ups.citasalud.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.ups.citasalud.application.port.out.CitaRepositoryPort;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.EstadoCita;
import org.ups.citasalud.infrastructure.persistence.entity.CitaJpaEntity;
import org.ups.citasalud.infrastructure.persistence.repository.CitaJpaRepository;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CitaRepositoryAdapter implements CitaRepositoryPort {

    private final CitaJpaRepository repository;

    @Override
    public Cita save(Cita cita) {
        return toDomain(repository.save(toEntity(cita)));
    }

    @Override
    public Optional<Cita> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private Cita toDomain(CitaJpaEntity e) {
        return new Cita(e.getId(), e.getPacienteId(), e.getMedicoId(),
                e.getDisponibilidadId(), e.getFecha(), e.getHoraInicio(), e.getHoraFin(),
                EstadoCita.valueOf(e.getEstado()), e.getFechaCreacion());
    }

    private CitaJpaEntity toEntity(Cita c) {
        return CitaJpaEntity.builder()
                .pacienteId(c.getPacienteId())
                .medicoId(c.getMedicoId())
                .disponibilidadId(c.getDisponibilidadId())
                .fecha(c.getFecha())
                .horaInicio(c.getHoraInicio())
                .horaFin(c.getHoraFin())
                .estado(c.getEstado().name())
                .fechaCreacion(c.getFechaCreacion())
                .build();
    }
}
