package org.ups.citasalud.domain.model;

import java.util.UUID;

public class Medico {

    private final UUID id;
    private final String nombre;
    private final String apellido;
    private final Especialidad especialidad;
    private final boolean activo;

    public Medico(UUID id, String nombre, String apellido, Especialidad especialidad, boolean activo) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("nombre es obligatorio");
        if (apellido == null || apellido.isBlank()) throw new IllegalArgumentException("apellido es obligatorio");
        if (especialidad == null) throw new IllegalArgumentException("especialidad es obligatoria");
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.especialidad = especialidad;
        this.activo = activo;
    }

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public Especialidad getEspecialidad() { return especialidad; }
    public boolean isActivo() { return activo; }
}
