package org.ups.citasalud.application.port.in;

import org.ups.citasalud.domain.model.Cita;

public interface ReservarCitaUseCase {
    Cita reservar(ReservarCitaCommand command);
}
