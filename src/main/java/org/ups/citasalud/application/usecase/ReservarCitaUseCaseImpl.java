package org.ups.citasalud.application.usecase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.ups.citasalud.application.port.in.ReservarCitaCommand;
import org.ups.citasalud.application.port.in.ReservarCitaUseCase;
import org.ups.citasalud.application.port.out.CitaRepositoryPort;
import org.ups.citasalud.application.port.out.DisponibilidadRepositoryPort;
import org.ups.citasalud.application.port.out.NotificacionPort;
import org.ups.citasalud.application.port.out.PacienteRepositoryPort;
import org.ups.citasalud.domain.exception.FranjaNoDisponibleException;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.Disponibilidad;
import org.ups.citasalud.domain.model.EstadoCita;
import org.ups.citasalud.domain.model.Paciente;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ReservarCitaUseCaseImpl implements ReservarCitaUseCase {

    private final DisponibilidadRepositoryPort disponibilidadPort;
    private final CitaRepositoryPort citaPort;
    private final PacienteRepositoryPort pacientePort;
    private final NotificacionPort notificacionPort;

    @Override
    public Cita reservar(ReservarCitaCommand command) {
        Disponibilidad disponibilidad = disponibilidadPort.findById(command.disponibilidadId())
                .orElseThrow(() -> new FranjaNoDisponibleException(command.disponibilidadId()));

        disponibilidad.marcarOcupada();
        disponibilidadPort.save(disponibilidad);

        Cita cita = new Cita(
                UUID.randomUUID(),
                command.pacienteId(),
                command.medicoId(),
                command.disponibilidadId(),
                disponibilidad.getFecha(),
                disponibilidad.getHoraInicio(),
                disponibilidad.getHoraFin(),
                EstadoCita.CONFIRMADA,
                LocalDateTime.now()
        );

        Cita citaGuardada = citaPort.save(cita);

        pacientePort.findById(command.pacienteId()).ifPresent(paciente ->
                enviarConfirmacion(paciente, disponibilidad)
        );

        return citaGuardada;
    }

    private void enviarConfirmacion(Paciente paciente, Disponibilidad disponibilidad) {
        String mensaje = String.format(
                "Su cita ha sido confirmada para el %s a las %s. ¡Le esperamos!",
                disponibilidad.getFecha(), disponibilidad.getHoraInicio()
        );
        notificacionPort.enviar(paciente.getTelefonoWhatsApp(), mensaje);
    }
}
