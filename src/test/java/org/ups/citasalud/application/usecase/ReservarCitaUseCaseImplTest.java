package org.ups.citasalud.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.citasalud.application.port.in.ReservarCitaCommand;
import org.ups.citasalud.application.port.out.CitaRepositoryPort;
import org.ups.citasalud.application.port.out.DisponibilidadRepositoryPort;
import org.ups.citasalud.application.port.out.NotificacionPort;
import org.ups.citasalud.application.port.out.PacienteRepositoryPort;
import org.ups.citasalud.domain.exception.FranjaNoDisponibleException;
import org.ups.citasalud.domain.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservarCitaUseCaseImplTest {

    @Mock DisponibilidadRepositoryPort disponibilidadPort;
    @Mock CitaRepositoryPort citaPort;
    @Mock PacienteRepositoryPort pacientePort;
    @Mock NotificacionPort notificacionPort;

    @InjectMocks
    ReservarCitaUseCaseImpl useCase;

    private UUID pacienteId;
    private UUID medicoId;
    private UUID disponibilidadId;
    private Disponibilidad disponibilidad;
    private Paciente paciente;

    @BeforeEach
    void setUp() {
        pacienteId      = UUID.randomUUID();
        medicoId        = UUID.randomUUID();
        disponibilidadId = UUID.randomUUID();

        disponibilidad = new Disponibilidad(disponibilidadId, medicoId,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 30),
                true, 0L);

        paciente = new Paciente(pacienteId, "Ana", "Torres",
                "+573001234567", "ana@test.com", "123456");
    }

    @Test
    void reservar_exitosa_retorna_cita_confirmada() {
        when(disponibilidadPort.findById(disponibilidadId)).thenReturn(Optional.of(disponibilidad));
        when(disponibilidadPort.save(any())).thenReturn(disponibilidad);
        when(citaPort.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(pacientePort.findById(pacienteId)).thenReturn(Optional.of(paciente));

        Cita cita = useCase.reservar(new ReservarCitaCommand(pacienteId, medicoId, disponibilidadId));

        assertThat(cita.getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
        verify(notificacionPort).enviar(eq("+573001234567"), anyString());
    }

    @Test
    void reservar_lanza_excepcion_cuando_franja_no_existe() {
        when(disponibilidadPort.findById(disponibilidadId)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                useCase.reservar(new ReservarCitaCommand(pacienteId, medicoId, disponibilidadId)))
                .isInstanceOf(FranjaNoDisponibleException.class);
    }

    @Test
    void reservar_lanza_excepcion_cuando_franja_ya_ocupada() {
        Disponibilidad ocupada = new Disponibilidad(disponibilidadId, medicoId,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 30),
                false, 1L);
        when(disponibilidadPort.findById(disponibilidadId)).thenReturn(Optional.of(ocupada));

        assertThatThrownBy(() ->
                useCase.reservar(new ReservarCitaCommand(pacienteId, medicoId, disponibilidadId)))
                .isInstanceOf(FranjaNoDisponibleException.class);
    }

    @Test
    void reservar_no_lanza_excepcion_si_paciente_no_encontrado() {
        when(disponibilidadPort.findById(disponibilidadId)).thenReturn(Optional.of(disponibilidad));
        when(disponibilidadPort.save(any())).thenReturn(disponibilidad);
        when(citaPort.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(pacientePort.findById(pacienteId)).thenReturn(Optional.empty());

        Cita cita = useCase.reservar(new ReservarCitaCommand(pacienteId, medicoId, disponibilidadId));

        assertThat(cita.getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
        verifyNoInteractions(notificacionPort);
    }
}
