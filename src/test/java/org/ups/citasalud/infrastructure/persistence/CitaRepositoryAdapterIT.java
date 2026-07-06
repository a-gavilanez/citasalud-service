package org.ups.citasalud.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.EstadoCita;
import org.ups.citasalud.infrastructure.persistence.adapter.CitaRepositoryAdapter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(CitaRepositoryAdapter.class)
class CitaRepositoryAdapterIT {

    @Autowired
    CitaRepositoryAdapter adapter;

    @Test
    void save_y_findById_retornan_cita_correctamente() {
        Cita cita = new Cita(null, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.now().plusDays(1), LocalTime.of(9, 0), LocalTime.of(9, 30),
                EstadoCita.CONFIRMADA, LocalDateTime.now());

        Cita saved = adapter.save(cita);

        assertThat(saved.getId()).isNotNull();
        Optional<Cita> found = adapter.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
    }

    @Test
    void findById_retorna_empty_para_id_inexistente() {
        Optional<Cita> found = adapter.findById(UUID.randomUUID());
        assertThat(found).isEmpty();
    }
}
