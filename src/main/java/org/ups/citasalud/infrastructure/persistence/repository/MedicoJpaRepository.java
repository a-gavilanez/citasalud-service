package org.ups.citasalud.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.ups.citasalud.infrastructure.persistence.entity.MedicoJpaEntity;

import java.util.List;
import java.util.UUID;

public interface MedicoJpaRepository extends JpaRepository<MedicoJpaEntity, UUID> {

    @Query("""
            SELECT m FROM MedicoJpaEntity m
            WHERE m.activo = true
              AND (:especialidad IS NULL OR m.especialidad = :especialidad)
              AND (:nombre IS NULL OR LOWER(CONCAT(m.nombre, ' ', m.apellido)) LIKE LOWER(CONCAT('%', :nombre, '%')))
            """)
    List<MedicoJpaEntity> findByEspecialidadAndNombre(
            @Param("especialidad") String especialidad,
            @Param("nombre") String nombre);
}
