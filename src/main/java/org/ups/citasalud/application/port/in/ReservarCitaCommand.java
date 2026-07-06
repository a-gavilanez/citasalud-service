package org.ups.citasalud.application.port.in;

import java.util.UUID;

public record ReservarCitaCommand(
        UUID pacienteId,
        UUID medicoId,
        UUID disponibilidadId
) {
    public ReservarCitaCommand {
        if (pacienteId == null) throw new IllegalArgumentException("pacienteId es obligatorio");
        if (medicoId == null) throw new IllegalArgumentException("medicoId es obligatorio");
        if (disponibilidadId == null) throw new IllegalArgumentException("disponibilidadId es obligatorio");
    }
}
