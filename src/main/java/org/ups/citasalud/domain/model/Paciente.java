package org.ups.citasalud.domain.model;

import java.util.UUID;

public class Paciente {

    private final UUID id;
    private final String nombre;
    private final String apellido;
    private final String telefonoWhatsApp;
    private final String email;
    private final String numeroDocumento;

    public Paciente(UUID id, String nombre, String apellido,
                    String telefonoWhatsApp, String email, String numeroDocumento) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("nombre es obligatorio");
        if (apellido == null || apellido.isBlank()) throw new IllegalArgumentException("apellido es obligatorio");
        if (telefonoWhatsApp == null || !telefonoWhatsApp.matches("^\\+\\d{7,15}$"))
            throw new IllegalArgumentException("telefonoWhatsApp debe estar en formato E.164");
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefonoWhatsApp = telefonoWhatsApp;
        this.email = email;
        this.numeroDocumento = numeroDocumento;
    }

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getTelefonoWhatsApp() { return telefonoWhatsApp; }
    public String getEmail() { return email; }
    public String getNumeroDocumento() { return numeroDocumento; }
}
