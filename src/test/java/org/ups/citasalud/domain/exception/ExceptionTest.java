package org.ups.citasalud.domain.exception;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionTest {

    @Test
    void franjaNoDisponibleException_tiene_mensaje_e_id() {
        UUID id = UUID.randomUUID();
        FranjaNoDisponibleException ex = new FranjaNoDisponibleException(id);
        assertThat(ex.getDisponibilidadId()).isEqualTo(id);
        assertThat(ex.getMessage()).contains(id.toString());
    }

    @Test
    void medicoNotFoundException_tiene_mensaje_e_id() {
        UUID id = UUID.randomUUID();
        MedicoNotFoundException ex = new MedicoNotFoundException(id);
        assertThat(ex.getMedicoId()).isEqualTo(id);
        assertThat(ex.getMessage()).contains(id.toString());
    }

    @Test
    void citaNotFoundException_tiene_mensaje_e_id() {
        UUID id = UUID.randomUUID();
        CitaNotFoundException ex = new CitaNotFoundException(id);
        assertThat(ex.getCitaId()).isEqualTo(id);
        assertThat(ex.getMessage()).contains(id.toString());
    }
}
