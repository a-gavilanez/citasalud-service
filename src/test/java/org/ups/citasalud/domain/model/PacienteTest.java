package org.ups.citasalud.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PacienteTest {

    private static final UUID ID = UUID.randomUUID();

    private Paciente valido() {
        return new Paciente(ID, "Ana", "Torres", "+573001234567", "ana@test.com", "12345678");
    }

    @Test
    void constructor_crea_paciente_valido() {
        Paciente p = valido();
        assertThat(p.getNombre()).isEqualTo("Ana");
        assertThat(p.getApellido()).isEqualTo("Torres");
        assertThat(p.getTelefonoWhatsApp()).isEqualTo("+573001234567");
    }

    @Test
    void constructor_lanza_excepcion_si_nombre_nulo() {
        assertThatThrownBy(() -> new Paciente(ID, null, "Torres", "+573001234567", "a@b.com", "123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nombre");
    }

    @Test
    void constructor_lanza_excepcion_si_nombre_en_blanco() {
        assertThatThrownBy(() -> new Paciente(ID, "  ", "Torres", "+573001234567", "a@b.com", "123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nombre");
    }

    @Test
    void constructor_lanza_excepcion_si_apellido_nulo() {
        assertThatThrownBy(() -> new Paciente(ID, "Ana", null, "+573001234567", "a@b.com", "123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("apellido");
    }

    @Test
    void constructor_lanza_excepcion_si_apellido_en_blanco() {
        assertThatThrownBy(() -> new Paciente(ID, "Ana", "", "+573001234567", "a@b.com", "123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("apellido");
    }

    @Test
    void constructor_lanza_excepcion_si_telefono_nulo() {
        assertThatThrownBy(() -> new Paciente(ID, "Ana", "Torres", null, "a@b.com", "123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("telefonoWhatsApp");
    }

    @Test
    void constructor_lanza_excepcion_si_telefono_formato_invalido() {
        assertThatThrownBy(() -> new Paciente(ID, "Ana", "Torres", "3001234567", "a@b.com", "123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("telefonoWhatsApp");
    }
}
