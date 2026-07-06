package org.ups.citasalud.domain.model;

import org.ups.citasalud.domain.exception.FranjaNoDisponibleException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class Disponibilidad {

    private final UUID id;
    private final UUID medicoId;
    private final LocalDate fecha;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private boolean disponible;
    private final Long version;

    public Disponibilidad(UUID id, UUID medicoId, LocalDate fecha,
                          LocalTime horaInicio, LocalTime horaFin,
                          boolean disponible, Long version) {
        if (medicoId == null) throw new IllegalArgumentException("medicoId es obligatorio");
        if (fecha == null) throw new IllegalArgumentException("fecha es obligatoria");
        if (horaInicio == null || horaFin == null) throw new IllegalArgumentException("horas son obligatorias");
        if (!horaFin.isAfter(horaInicio)) throw new IllegalArgumentException("horaFin debe ser posterior a horaInicio");
        this.id = id;
        this.medicoId = medicoId;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.disponible = disponible;
        this.version = version;
    }

    public void marcarOcupada() {
        if (!this.disponible) {
            throw new FranjaNoDisponibleException(this.id);
        }
        this.disponible = false;
    }

    public UUID getId() { return id; }
    public UUID getMedicoId() { return medicoId; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public boolean isDisponible() { return disponible; }
    public Long getVersion() { return version; }
}
