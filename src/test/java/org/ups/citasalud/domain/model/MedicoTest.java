package org.ups.citasalud.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MedicoTest {

    private static final UUID ID = UUID.randomUUID();

    private Medico valido() {
        return new Medico(ID, "Carlos", "Ramírez", Especialidad.MEDICINA_GENERAL, true);
    }

    @Test
    void constructor_crea_medico_valido() {
        Medico m = valido();
        assertThat(m.getNombre()).isEqualTo("Carlos");
        assertThat(m.getEspecialidad()).isEqualTo(Especialidad.MEDICINA_GENERAL);
        assertThat(m.isActivo()).isTrue();
    }

    @Test
    void constructor_lanza_excepcion_si_nombre_nulo() {
        assertThatThrownBy(() -> new Medico(ID, null, "Ramírez", Especialidad.MEDICINA_GENERAL, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nombre");
    }

    @Test
    void constructor_lanza_excepcion_si_nombre_en_blanco() {
        assertThatThrownBy(() -> new Medico(ID, "  ", "Ramírez", Especialidad.MEDICINA_GENERAL, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nombre");
    }

    @Test
    void constructor_lanza_excepcion_si_apellido_nulo() {
        assertThatThrownBy(() -> new Medico(ID, "Carlos", null, Especialidad.MEDICINA_GENERAL, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("apellido");
    }

    @Test
    void constructor_lanza_excepcion_si_apellido_en_blanco() {
        assertThatThrownBy(() -> new Medico(ID, "Carlos", "", Especialidad.MEDICINA_GENERAL, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("apellido");
    }

    @Test
    void constructor_lanza_excepcion_si_especialidad_nula() {
        assertThatThrownBy(() -> new Medico(ID, "Carlos", "Ramírez", null, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("especialidad");
    }
}
