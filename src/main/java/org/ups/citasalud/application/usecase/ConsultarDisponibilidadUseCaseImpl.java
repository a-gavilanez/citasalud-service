package org.ups.citasalud.application.usecase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.ups.citasalud.application.port.in.ConsultarDisponibilidadUseCase;
import org.ups.citasalud.application.port.out.DisponibilidadRepositoryPort;
import org.ups.citasalud.application.port.out.MedicoRepositoryPort;
import org.ups.citasalud.domain.exception.MedicoNotFoundException;
import org.ups.citasalud.domain.model.Disponibilidad;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConsultarDisponibilidadUseCaseImpl implements ConsultarDisponibilidadUseCase {

    private final MedicoRepositoryPort medicoRepositoryPort;
    private final DisponibilidadRepositoryPort disponibilidadRepositoryPort;

    @Override
    public List<Disponibilidad> consultar(UUID medicoId, LocalDate desde, LocalDate hasta) {
        medicoRepositoryPort.findById(medicoId)
                .orElseThrow(() -> new MedicoNotFoundException(medicoId));
        return disponibilidadRepositoryPort.findByMedicoIdAndFechaBetween(medicoId, desde, hasta);
    }
}
