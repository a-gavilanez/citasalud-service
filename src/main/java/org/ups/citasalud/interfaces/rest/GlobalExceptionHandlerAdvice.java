package org.ups.citasalud.interfaces.rest;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.OptimisticLockingFailureException;
import org.ups.citasalud.domain.exception.CitaNotFoundException;
import org.ups.citasalud.domain.exception.FranjaNoDisponibleException;
import org.ups.citasalud.domain.exception.MedicoNotFoundException;
import org.ups.citasalud.interfaces.rest.dto.ErrorDto;

import java.time.Instant;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandlerAdvice {

    @ExceptionHandler(FranjaNoDisponibleException.class)
    public ResponseEntity<ErrorDto> handleFranjaNoDisponible(FranjaNoDisponibleException ex) {
        log.warn("Franja no disponible: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorDto(
                "FRANJA_NO_DISPONIBLE",
                "La franja horaria seleccionada ya no está disponible. Por favor elige otra.",
                List.of(),
                Instant.now()
        ));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorDto> handleOptimisticLocking(OptimisticLockingFailureException ex) {
        log.warn("Conflicto de concurrencia: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorDto(
                "FRANJA_NO_DISPONIBLE",
                "La franja horaria seleccionada ya no está disponible. Por favor elige otra.",
                List.of(),
                Instant.now()
        ));
    }

    @ExceptionHandler(MedicoNotFoundException.class)
    public ResponseEntity<ErrorDto> handleMedicoNotFound(MedicoNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(
                "MEDICO_NOT_FOUND",
                ex.getMessage(),
                List.of(),
                Instant.now()
        ));
    }

    @ExceptionHandler(CitaNotFoundException.class)
    public ResponseEntity<ErrorDto> handleCitaNotFound(CitaNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto(
                "CITA_NOT_FOUND",
                ex.getMessage(),
                List.of(),
                Instant.now()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleValidation(MethodArgumentNotValidException ex) {
        List<String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new ErrorDto(
                "VALIDATION_ERROR",
                "Los datos de la solicitud contienen errores.",
                detalles,
                Instant.now()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleGeneric(Exception ex) {
        log.error("Error inesperado", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorDto(
                "INTERNAL_ERROR",
                "Ocurrió un error inesperado. Por favor intente más tarde.",
                List.of(),
                Instant.now()
        ));
    }
}
