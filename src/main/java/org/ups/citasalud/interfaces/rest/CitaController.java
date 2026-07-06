package org.ups.citasalud.interfaces.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.ups.citasalud.application.port.in.ObtenerCitaUseCase;
import org.ups.citasalud.application.port.in.ReservarCitaCommand;
import org.ups.citasalud.application.port.in.ReservarCitaUseCase;
import org.ups.citasalud.application.port.out.MedicoRepositoryPort;
import org.ups.citasalud.application.port.out.PacienteRepositoryPort;
import org.ups.citasalud.domain.exception.MedicoNotFoundException;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.Medico;
import org.ups.citasalud.domain.model.Paciente;
import org.ups.citasalud.interfaces.rest.generated.api.CitasApi;
import org.ups.citasalud.interfaces.rest.generated.model.CitaResponse;
import org.ups.citasalud.interfaces.rest.generated.model.ReservarCitaRequest;
import org.ups.citasalud.interfaces.rest.mapper.CitaRestMapper;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class CitaController implements CitasApi {

    private final ReservarCitaUseCase reservarCitaUseCase;
    private final ObtenerCitaUseCase obtenerCitaUseCase;
    private final MedicoRepositoryPort medicoPort;
    private final PacienteRepositoryPort pacientePort;
    private final CitaRestMapper mapper;

    @Override
    public ResponseEntity<CitaResponse> reservarCita(@Valid @RequestBody ReservarCitaRequest request) {
        ReservarCitaCommand command = new ReservarCitaCommand(
                request.getPacienteId(), request.getMedicoId(), request.getDisponibilidadId());
        Cita cita = reservarCitaUseCase.reservar(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(buildCitaResponse(cita));
    }

    @Override
    public ResponseEntity<CitaResponse> obtenerCita(UUID citaId) {
        Cita cita = obtenerCitaUseCase.obtener(citaId);
        return ResponseEntity.ok(buildCitaResponse(cita));
    }

    private CitaResponse buildCitaResponse(Cita cita) {
        Paciente paciente = pacientePort.findById(cita.getPacienteId())
                .orElseThrow(() -> new IllegalStateException(
                        "Paciente no encontrado para la cita " + cita.getId()));
        Medico medico = medicoPort.findById(cita.getMedicoId())
                .orElseThrow(() -> new MedicoNotFoundException(cita.getMedicoId()));
        return mapper.toCitaResponse(cita, paciente, medico);
    }
}
