package org.ups.citasalud.interfaces.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.ups.citasalud.application.port.in.ConsultarDisponibilidadUseCase;
import org.ups.citasalud.application.port.in.ListarMedicosUseCase;
import org.ups.citasalud.interfaces.rest.generated.api.MedicosApi;
import org.ups.citasalud.interfaces.rest.generated.model.DisponibilidadResponse;
import org.ups.citasalud.interfaces.rest.generated.model.Especialidad;
import org.ups.citasalud.interfaces.rest.generated.model.MedicoResponse;
import org.ups.citasalud.interfaces.rest.mapper.CitaRestMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class MedicoController implements MedicosApi {

    private final ListarMedicosUseCase listarMedicosUseCase;
    private final ConsultarDisponibilidadUseCase consultarDisponibilidadUseCase;
    private final CitaRestMapper mapper;

    @Override
    public ResponseEntity<List<MedicoResponse>> listarMedicos(Especialidad especialidad, String nombre) {
        String esp = especialidad != null ? especialidad.getValue() : null;
        List<MedicoResponse> medicos = listarMedicosUseCase.listar(esp, nombre)
                .stream()
                .map(mapper::toMedicoResponse)
                .toList();
        return ResponseEntity.ok(medicos);
    }

    @Override
    public ResponseEntity<DisponibilidadResponse> consultarDisponibilidad(
            UUID medicoId, LocalDate fechaDesde, LocalDate fechaHasta) {
        LocalDate desde = fechaDesde != null ? fechaDesde : LocalDate.now();
        LocalDate hasta = fechaHasta != null ? fechaHasta : desde.plusDays(30);
        return ResponseEntity.ok(
                mapper.toDisponibilidadResponse(
                        consultarDisponibilidadUseCase.consultar(medicoId, desde, hasta)));
    }
}
