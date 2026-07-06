package org.ups.citasalud.application.usecase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.citasalud.application.port.out.DisponibilidadRepositoryPort;
import org.ups.citasalud.application.port.out.MedicoRepositoryPort;
import org.ups.citasalud.domain.exception.MedicoNotFoundException;
import org.ups.citasalud.domain.model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsultarDisponibilidadUseCaseImplTest {

    @Mock MedicoRepositoryPort medicoPort;
    @Mock DisponibilidadRepositoryPort disponibilidadPort;

    @InjectMocks
    ConsultarDisponibilidadUseCaseImpl useCase;

    @Test
    void consultar_retorna_lista_cuando_medico_existe() {
        UUID medicoId = UUID.randomUUID();
        Medico medico = new Medico(medicoId, "Carlos", "Ramirez",
                Especialidad.MEDICINA_GENERAL, true);
        Disponibilidad disp = new Disponibilidad(UUID.randomUUID(), medicoId,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 30), true, 0L);

        when(medicoPort.findById(medicoId)).thenReturn(Optional.of(medico));
        when(disponibilidadPort.findByMedicoIdAndFechaBetween(eq(medicoId), any(), any()))
                .thenReturn(List.of(disp));

        List<Disponibilidad> result = useCase.consultar(medicoId,
                LocalDate.now(), LocalDate.now().plusDays(7));

        assertThat(result).hasSize(1);
    }

    @Test
    void consultar_lanza_excepcion_cuando_medico_no_existe() {
        UUID medicoId = UUID.randomUUID();
        when(medicoPort.findById(medicoId)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                useCase.consultar(medicoId, LocalDate.now(), LocalDate.now().plusDays(7)))
                .isInstanceOf(MedicoNotFoundException.class);
    }
}
