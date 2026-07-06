package org.ups.citasalud.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.citasalud.infrastructure.persistence.entity.DisponibilidadJpaEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DisponibilidadJpaRepository extends JpaRepository<DisponibilidadJpaEntity, UUID> {

    List<DisponibilidadJpaEntity> findByMedicoIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(
            UUID medicoId, LocalDate desde, LocalDate hasta);
}
