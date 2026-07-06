package org.ups.citasalud.domain.model;

import org.junit.jupiter.api.Test;
import org.ups.citasalud.domain.exception.FranjaNoDisponibleException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class DisponibilidadTest {

    private Disponibilidad disponibilidadDisponible() {
        return new Disponibilidad(UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 30),
                true, 0L);
    }

    private Disponibilidad disponibilidadOcupada() {
        return new Disponibilidad(UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 30),
                false, 1L);
    }

    @Test
    void marcarOcupada_cambia_disponible_a_false() {
        Disponibilidad d = disponibilidadDisponible();
        d.marcarOcupada();
        assertThat(d.isDisponible()).isFalse();
    }

    @Test
    void marcarOcupada_lanza_excepcion_si_ya_ocupada() {
        Disponibilidad d = disponibilidadOcupada();
        assertThatThrownBy(d::marcarOcupada)
                .isInstanceOf(FranjaNoDisponibleException.class);
    }

    @Test
    void constructor_valida_horaFin_posterior_a_horaInicio() {
        assertThatThrownBy(() -> new Disponibilidad(
                UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.now(),
                LocalTime.of(10, 0), LocalTime.of(9, 0),
                true, 0L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("horaFin");
    }

    @Test
    void constructor_valida_medicoId_no_nulo() {
        assertThatThrownBy(() -> new Disponibilidad(
                UUID.randomUUID(), null,
                LocalDate.now(),
                LocalTime.of(9, 0), LocalTime.of(9, 30),
                true, 0L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructor_valida_fecha_no_nula() {
        assertThatThrownBy(() -> new Disponibilidad(
                UUID.randomUUID(), UUID.randomUUID(),
                null,
                LocalTime.of(9, 0), LocalTime.of(9, 30),
                true, 0L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("fecha");
    }

    @Test
    void constructor_valida_horas_no_nulas() {
        assertThatThrownBy(() -> new Disponibilidad(
                UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.now(),
                null, LocalTime.of(9, 30),
                true, 0L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("horas");
    }
}
