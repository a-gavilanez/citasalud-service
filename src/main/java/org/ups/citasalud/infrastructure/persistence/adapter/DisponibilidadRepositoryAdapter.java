package org.ups.citasalud.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.ups.citasalud.application.port.out.DisponibilidadRepositoryPort;
import org.ups.citasalud.domain.exception.FranjaNoDisponibleException;
import org.ups.citasalud.domain.model.Disponibilidad;
import org.ups.citasalud.infrastructure.persistence.entity.DisponibilidadJpaEntity;
import org.ups.citasalud.infrastructure.persistence.repository.DisponibilidadJpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DisponibilidadRepositoryAdapter implements DisponibilidadRepositoryPort {

    private final DisponibilidadJpaRepository repository;

    @Override
    public Optional<Disponibilidad> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Disponibilidad save(Disponibilidad disponibilidad) {
        try {
            DisponibilidadJpaEntity entity = toEntity(disponibilidad);
            Disponibilidad saved = toDomain(repository.save(entity));
            repository.flush();
            return saved;
        } catch (OptimisticLockingFailureException e) {
            throw new FranjaNoDisponibleException(disponibilidad.getId());
        }
    }

    @Override
    public List<Disponibilidad> findByMedicoIdAndFechaBetween(UUID medicoId, LocalDate desde, LocalDate hasta) {
        return repository.findByMedicoIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(medicoId, desde, hasta)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private Disponibilidad toDomain(DisponibilidadJpaEntity e) {
        return new Disponibilidad(e.getId(), e.getMedicoId(), e.getFecha(),
                e.getHoraInicio(), e.getHoraFin(), e.isDisponible(), e.getVersion());
    }

    private DisponibilidadJpaEntity toEntity(Disponibilidad d) {
        return DisponibilidadJpaEntity.builder()
                .id(d.getId())
                .medicoId(d.getMedicoId())
                .fecha(d.getFecha())
                .horaInicio(d.getHoraInicio())
                .horaFin(d.getHoraFin())
                .disponible(d.isDisponible())
                .version(d.getVersion())
                .build();
    }
}
