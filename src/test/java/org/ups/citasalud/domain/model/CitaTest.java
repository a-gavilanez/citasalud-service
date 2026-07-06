package org.ups.citasalud.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class CitaTest {

    @Test
    void cita_creada_con_estado_confirmada() {
        Cita cita = new Cita(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(9, 30),
                EstadoCita.CONFIRMADA, LocalDateTime.now());
        assertThat(cita.getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
    }

    @Test
    void constructor_valida_pacienteId_no_nulo() {
        assertThatThrownBy(() -> new Cita(UUID.randomUUID(), null, UUID.randomUUID(),
                UUID.randomUUID(), LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(9, 30),
                EstadoCita.CONFIRMADA, LocalDateTime.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pacienteId");
    }

    @Test
    void constructor_valida_medicoId_no_nulo() {
        assertThatThrownBy(() -> new Cita(UUID.randomUUID(), UUID.randomUUID(), null,
                UUID.randomUUID(), LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(9, 30),
                EstadoCita.CONFIRMADA, LocalDateTime.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("medicoId");
    }

    @Test
    void constructor_valida_disponibilidadId_no_nulo() {
        assertThatThrownBy(() -> new Cita(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                null, LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(9, 30),
                EstadoCita.CONFIRMADA, LocalDateTime.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("disponibilidadId");
    }
}
