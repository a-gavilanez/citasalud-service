package org.ups.citasalud.interfaces.rest.mapper;

import org.junit.jupiter.api.Test;
import org.ups.citasalud.domain.model.*;
import org.ups.citasalud.interfaces.rest.generated.model.CitaResponse;
import org.ups.citasalud.interfaces.rest.generated.model.DisponibilidadResponse;
import org.ups.citasalud.interfaces.rest.generated.model.MedicoResponse;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CitaRestMapperTest {

    private final CitaRestMapper mapper = new CitaRestMapper();

    @Test
    void toMedicoResponse_mapea_correctamente() {
        Medico medico = new Medico(UUID.randomUUID(), "Carlos", "Ramirez",
                Especialidad.MEDICINA_GENERAL, true);

        MedicoResponse dto = mapper.toMedicoResponse(medico);

        assertThat(dto.getNombre()).isEqualTo("Carlos");
        assertThat(dto.getEspecialidad().getValue()).isEqualTo("MEDICINA_GENERAL");
        assertThat(dto.getActivo()).isTrue();
    }

    @Test
    void toCitaResponse_mapea_cita_con_paciente_y_medico() {
        UUID citaId = UUID.randomUUID();
        Cita cita = new Cita(citaId, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.of(2026, 7, 15), LocalTime.of(9, 0), LocalTime.of(9, 30),
                EstadoCita.CONFIRMADA, LocalDateTime.now());
        Paciente paciente = new Paciente(UUID.randomUUID(), "Ana", "Torres",
                "+573001234567", "ana@test.com", "123");
        Medico medico = new Medico(UUID.randomUUID(), "Carlos", "Ramirez",
                Especialidad.MEDICINA_GENERAL, true);

        CitaResponse dto = mapper.toCitaResponse(cita, paciente, medico);

        assertThat(dto.getId()).isEqualTo(citaId);
        assertThat(dto.getFecha()).isEqualTo(LocalDate.of(2026, 7, 15));
        assertThat(dto.getHoraInicio()).isEqualTo("09:00");
        assertThat(dto.getEstado().getValue()).isEqualTo("CONFIRMADA");
        assertThat(dto.getPaciente().getNombre()).isEqualTo("Ana");
    }

    @Test
    void toDisponibilidadResponse_mapea_lista_de_franjas() {
        UUID medicoId = UUID.randomUUID();
        Disponibilidad d = new Disponibilidad(UUID.randomUUID(), medicoId,
                LocalDate.of(2026, 7, 15), LocalTime.of(9, 0), LocalTime.of(9, 30), true, 0L);

        DisponibilidadResponse dto = mapper.toDisponibilidadResponse(List.of(d));

        assertThat(dto.getMedicoId()).isEqualTo(medicoId);
        assertThat(dto.getFranjas()).hasSize(1);
        assertThat(dto.getFranjas().get(0).getDisponible()).isTrue();
    }

    @Test
    void toDisponibilidadResponse_lista_vacia_retorna_dto_sin_medicoId() {
        DisponibilidadResponse dto = mapper.toDisponibilidadResponse(List.of());
        assertThat(dto.getFranjas()).isEmpty();
    }
}
