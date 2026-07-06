package org.ups.citasalud.interfaces.rest;

import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.ups.citasalud.domain.exception.CitaNotFoundException;
import org.ups.citasalud.domain.exception.FranjaNoDisponibleException;
import org.ups.citasalud.domain.exception.MedicoNotFoundException;
import org.ups.citasalud.interfaces.rest.dto.ErrorDto;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerAdviceTest {

    private final GlobalExceptionHandlerAdvice advice = new GlobalExceptionHandlerAdvice();

    @Test
    void handleFranjaNoDisponible_retorna_409() {
        ResponseEntity<ErrorDto> response = advice.handleFranjaNoDisponible(
                new FranjaNoDisponibleException(UUID.randomUUID()));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().codigo()).isEqualTo("FRANJA_NO_DISPONIBLE");
    }

    @Test
    void handleOptimisticLocking_retorna_409() {
        ResponseEntity<ErrorDto> response = advice.handleOptimisticLocking(
                new OptimisticLockingFailureException("conflict"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().codigo()).isEqualTo("FRANJA_NO_DISPONIBLE");
    }

    @Test
    void handleMedicoNotFound_retorna_404() {
        ResponseEntity<ErrorDto> response = advice.handleMedicoNotFound(
                new MedicoNotFoundException(UUID.randomUUID()));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().codigo()).isEqualTo("MEDICO_NOT_FOUND");
    }

    @Test
    void handleCitaNotFound_retorna_404() {
        ResponseEntity<ErrorDto> response = advice.handleCitaNotFound(
                new CitaNotFoundException(UUID.randomUUID()));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().codigo()).isEqualTo("CITA_NOT_FOUND");
    }

    @Test
    void handleGeneric_retorna_500() {
        ResponseEntity<ErrorDto> response = advice.handleGeneric(new RuntimeException("boom"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().codigo()).isEqualTo("INTERNAL_ERROR");
    }
}
