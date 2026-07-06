package org.ups.citasalud.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "pacientes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PacienteJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(name = "telefono_whatsapp", nullable = false, unique = true, length = 20)
    private String telefonoWhatsApp;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "numero_documento", nullable = false, unique = true, length = 50)
    private String numeroDocumento;
}
