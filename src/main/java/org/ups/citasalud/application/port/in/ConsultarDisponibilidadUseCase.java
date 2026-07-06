package org.ups.citasalud.application.port.in;

import org.ups.citasalud.domain.model.Disponibilidad;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ConsultarDisponibilidadUseCase {
    List<Disponibilidad> consultar(UUID medicoId, LocalDate desde, LocalDate hasta);
}
