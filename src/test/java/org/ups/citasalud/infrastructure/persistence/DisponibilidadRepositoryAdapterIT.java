package org.ups.citasalud.infrastructure.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.ups.citasalud.domain.model.Disponibilidad;
import org.ups.citasalud.infrastructure.persistence.adapter.DisponibilidadRepositoryAdapter;
import org.ups.citasalud.infrastructure.persistence.entity.DisponibilidadJpaEntity;
import org.ups.citasalud.infrastructure.persistence.repository.DisponibilidadJpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(DisponibilidadRepositoryAdapter.class)
class DisponibilidadRepositoryAdapterIT {

    @Autowired
    DisponibilidadRepositoryAdapter adapter;
    @Autowired
    DisponibilidadJpaRepository repo;

    private UUID medicoId;

    @BeforeEach
    void setUp() {
        medicoId = UUID.randomUUID();
        repo.deleteAll();
    }

    @Test
    void findByMedicoIdAndFechaBetween_retorna_franjas_en_rango() {
        LocalDate hoy = LocalDate.now();
        saveDisponibilidad(medicoId, hoy.plusDays(1), true);
        saveDisponibilidad(medicoId, hoy.plusDays(5), true);
        saveDisponibilidad(medicoId, hoy.plusDays(40), true);

        List<Disponibilidad> result = adapter.findByMedicoIdAndFechaBetween(
                medicoId, hoy, hoy.plusDays(7));

        assertThat(result).hasSize(2);
    }

    @Test
    void save_persiste_franja_correctamente() {
        Disponibilidad disp = new Disponibilidad(null, medicoId,
                LocalDate.now().plusDays(2),
                LocalTime.of(10, 0), LocalTime.of(10, 30), true, null);

        Disponibilidad saved = adapter.save(disp);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.isDisponible()).isTrue();
    }

    private void saveDisponibilidad(UUID mId, LocalDate fecha, boolean disponible) {
        repo.save(DisponibilidadJpaEntity.builder()
                .medicoId(mId)
                .fecha(fecha)
                .horaInicio(LocalTime.of(9, 0))
                .horaFin(LocalTime.of(9, 30))
                .disponible(disponible)
                .version(0L)
                .build());
    }
}
