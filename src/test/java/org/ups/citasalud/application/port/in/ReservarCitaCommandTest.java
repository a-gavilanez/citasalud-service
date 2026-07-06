package org.ups.citasalud.application.port.in;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservarCitaCommandTest {

    private static final UUID P = UUID.randomUUID();
    private static final UUID M = UUID.randomUUID();
    private static final UUID D = UUID.randomUUID();

    @Test
    void constructor_crea_comando_valido() {
        ReservarCitaCommand cmd = new ReservarCitaCommand(P, M, D);
        assertThat(cmd.pacienteId()).isEqualTo(P);
        assertThat(cmd.medicoId()).isEqualTo(M);
        assertThat(cmd.disponibilidadId()).isEqualTo(D);
    }

    @Test
    void constructor_lanza_excepcion_si_pacienteId_nulo() {
        assertThatThrownBy(() -> new ReservarCitaCommand(null, M, D))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pacienteId");
    }

    @Test
    void constructor_lanza_excepcion_si_medicoId_nulo() {
        assertThatThrownBy(() -> new ReservarCitaCommand(P, null, D))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("medicoId");
    }

    @Test
    void constructor_lanza_excepcion_si_disponibilidadId_nulo() {
        assertThatThrownBy(() -> new ReservarCitaCommand(P, M, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("disponibilidadId");
    }
}
