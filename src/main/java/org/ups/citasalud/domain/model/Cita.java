package org.ups.citasalud.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public class Cita {

    private final UUID id;
    private final UUID pacienteId;
    private final UUID medicoId;
    private final UUID disponibilidadId;
    private final LocalDate fecha;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private EstadoCita estado;
    private final LocalDateTime fechaCreacion;

    public Cita(UUID id, UUID pacienteId, UUID medicoId, UUID disponibilidadId,
                LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
                EstadoCita estado, LocalDateTime fechaCreacion) {
        if (pacienteId == null) throw new IllegalArgumentException("pacienteId es obligatorio");
        if (medicoId == null) throw new IllegalArgumentException("medicoId es obligatorio");
        if (disponibilidadId == null) throw new IllegalArgumentException("disponibilidadId es obligatorio");
        if (fecha == null) throw new IllegalArgumentException("fecha es obligatoria");
        if (estado == null) throw new IllegalArgumentException("estado es obligatorio");
        this.id = id;
        this.pacienteId = pacienteId;
        this.medicoId = medicoId;
        this.disponibilidadId = disponibilidadId;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
    }

    public UUID getId() { return id; }
    public UUID getPacienteId() { return pacienteId; }
    public UUID getMedicoId() { return medicoId; }
    public UUID getDisponibilidadId() { return disponibilidadId; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public EstadoCita getEstado() { return estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}
