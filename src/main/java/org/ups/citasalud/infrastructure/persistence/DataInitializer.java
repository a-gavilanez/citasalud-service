package org.ups.citasalud.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.ups.citasalud.infrastructure.persistence.repository.PacienteJpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    public static final UUID PACIENTE_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440010");
    public static final UUID MEDICO_ID   = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    public static final UUID DISP_ID_1   = UUID.fromString("550e8400-e29b-41d4-a716-446655440020");
    public static final UUID DISP_ID_2   = UUID.fromString("550e8400-e29b-41d4-a716-446655440021");

    private final PacienteJpaRepository pacienteRepo;
    private final JdbcTemplate jdbc;

    @Override
    public void run(String... args) {
        if (pacienteRepo.count() > 0) return;

        jdbc.update(
            "INSERT INTO pacientes (id, nombre, apellido, email, numero_documento, telefono_whatsapp) VALUES (?,?,?,?,?,?)",
            PACIENTE_ID.toString(), "Ana", "Torres", "ana.torres@example.com", "1234567890", "+573001234567"
        );

        jdbc.update(
            "INSERT INTO medicos (id, nombre, apellido, especialidad, activo) VALUES (?,?,?,?,?)",
            MEDICO_ID.toString(), "Carlos", "Ramírez", "MEDICINA_GENERAL", true
        );

        LocalDate fecha = LocalDate.now().plusDays(5);
        LocalTime t900 = LocalTime.of(9, 0);
        LocalTime t930 = LocalTime.of(9, 30);
        LocalTime t1000 = LocalTime.of(10, 0);

        jdbc.update(
            "INSERT INTO disponibilidades (id, medico_id, fecha, hora_inicio, hora_fin, disponible, version) VALUES (?,?,?,?,?,?,?)",
            DISP_ID_1.toString(), MEDICO_ID.toString(),
            java.sql.Date.valueOf(fecha), java.sql.Time.valueOf(t900), java.sql.Time.valueOf(t930), true, 0L
        );

        jdbc.update(
            "INSERT INTO disponibilidades (id, medico_id, fecha, hora_inicio, hora_fin, disponible, version) VALUES (?,?,?,?,?,?,?)",
            DISP_ID_2.toString(), MEDICO_ID.toString(),
            java.sql.Date.valueOf(fecha), java.sql.Time.valueOf(t930), java.sql.Time.valueOf(t1000), true, 0L
        );

        log.info("Datos de prueba inicializados.");
    }
}
