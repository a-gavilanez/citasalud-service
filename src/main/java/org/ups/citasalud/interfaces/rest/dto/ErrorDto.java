package org.ups.citasalud.interfaces.rest.dto;

import java.time.Instant;
import java.util.List;

public record ErrorDto(
        String codigo,
        String mensaje,
        List<String> detalles,
        Instant timestamp
) {}
