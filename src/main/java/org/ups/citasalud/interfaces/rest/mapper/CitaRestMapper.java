package org.ups.citasalud.interfaces.rest.mapper;

import org.springframework.stereotype.Component;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.Disponibilidad;
import org.ups.citasalud.domain.model.Medico;
import org.ups.citasalud.domain.model.Paciente;
import org.ups.citasalud.interfaces.rest.generated.model.*;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class CitaRestMapper {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public CitaResponse toCitaResponse(Cita cita, Paciente paciente, Medico medico) {
        return new CitaResponse(
                cita.getId(),
                new PacienteResumen(paciente.getId(), paciente.getNombre(), paciente.getApellido()),
                toMedicoResponse(medico),
                cita.getFecha(),
                cita.getHoraInicio().format(TIME_FMT),
                cita.getHoraFin().format(TIME_FMT),
                EstadoCita.fromValue(cita.getEstado().name()),
                cita.getFechaCreacion().atOffset(ZoneOffset.UTC)
        );
    }

    public MedicoResponse toMedicoResponse(Medico medico) {
        return new MedicoResponse(
                medico.getId(),
                medico.getNombre(),
                medico.getApellido(),
                Especialidad.fromValue(medico.getEspecialidad().name()),
                medico.isActivo()
        );
    }

    public DisponibilidadResponse toDisponibilidadResponse(List<Disponibilidad> franjas) {
        if (franjas.isEmpty()) {
            return new DisponibilidadResponse(null, List.of());
        }
        return new DisponibilidadResponse(
                franjas.get(0).getMedicoId(),
                franjas.stream().map(this::toFranjaResponse).toList()
        );
    }

    private FranjaHorariaResponse toFranjaResponse(Disponibilidad d) {
        return new FranjaHorariaResponse(
                d.getId(),
                d.getFecha(),
                d.getHoraInicio().format(TIME_FMT),
                d.getHoraFin().format(TIME_FMT),
                d.isDisponible()
        );
    }
}
