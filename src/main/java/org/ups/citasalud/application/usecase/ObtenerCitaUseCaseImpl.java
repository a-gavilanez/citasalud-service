package org.ups.citasalud.application.usecase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.ups.citasalud.application.port.in.ObtenerCitaUseCase;
import org.ups.citasalud.application.port.out.CitaRepositoryPort;
import org.ups.citasalud.domain.exception.CitaNotFoundException;
import org.ups.citasalud.domain.model.Cita;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ObtenerCitaUseCaseImpl implements ObtenerCitaUseCase {

    private final CitaRepositoryPort citaRepositoryPort;

    @Override
    public Cita obtener(UUID citaId) {
        return citaRepositoryPort.findById(citaId)
                .orElseThrow(() -> new CitaNotFoundException(citaId));
    }
}
