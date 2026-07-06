package org.ups.citasalud.interfaces.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.ups.citasalud.infrastructure.persistence.entity.DisponibilidadJpaEntity;
import org.ups.citasalud.infrastructure.persistence.entity.MedicoJpaEntity;
import org.ups.citasalud.infrastructure.persistence.entity.PacienteJpaEntity;
import org.ups.citasalud.infrastructure.persistence.repository.CitaJpaRepository;
import org.ups.citasalud.infrastructure.persistence.repository.DisponibilidadJpaRepository;
import org.ups.citasalud.infrastructure.persistence.repository.MedicoJpaRepository;
import org.ups.citasalud.infrastructure.persistence.repository.PacienteJpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CitaControllerIT {

    @Autowired MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired MedicoJpaRepository medicoRepo;
    @Autowired PacienteJpaRepository pacienteRepo;
    @Autowired DisponibilidadJpaRepository disponibilidadRepo;
    @Autowired CitaJpaRepository citaRepo;

    private UUID medicoId;
    private UUID pacienteId;
    private UUID disponibilidadId;

    @BeforeEach
    void setUp() {
        citaRepo.deleteAll();
        disponibilidadRepo.deleteAll();
        medicoRepo.deleteAll();
        pacienteRepo.deleteAll();

        medicoId = medicoRepo.save(MedicoJpaEntity.builder()
                .nombre("Carlos").apellido("Ramirez")
                .especialidad("MEDICINA_GENERAL").activo(true).build()).getId();

        pacienteId = pacienteRepo.save(PacienteJpaEntity.builder()
                .nombre("Ana").apellido("Torres")
                .telefonoWhatsApp("+573001234567")
                .email("ana@test.com").numeroDocumento("123456").build()).getId();

        disponibilidadId = disponibilidadRepo.save(DisponibilidadJpaEntity.builder()
                .medicoId(medicoId)
                .fecha(LocalDate.now().plusDays(3))
                .horaInicio(LocalTime.of(9, 0))
                .horaFin(LocalTime.of(9, 30))
                .disponible(true)
                .version(0L).build()).getId();
    }

    @Test
    void reservarCita_retorna_201_con_cita_confirmada() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "pacienteId", pacienteId,
                "medicoId", medicoId,
                "disponibilidadId", disponibilidadId
        ));

        mockMvc.perform(post("/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"))
                .andExpect(jsonPath("$.paciente.nombre").value("Ana"))
                .andExpect(jsonPath("$.medico.especialidad").value("MEDICINA_GENERAL"));
    }

    @Test
    void reservarCita_retorna_409_cuando_franja_ya_ocupada() throws Exception {
        disponibilidadRepo.findById(disponibilidadId).ifPresent(d -> {
            d.setDisponible(false);
            disponibilidadRepo.save(d);
        });

        String body = objectMapper.writeValueAsString(Map.of(
                "pacienteId", pacienteId,
                "medicoId", medicoId,
                "disponibilidadId", disponibilidadId
        ));

        mockMvc.perform(post("/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("FRANJA_NO_DISPONIBLE"));
    }

    @Test
    void obtenerCita_retorna_200_para_cita_existente() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "pacienteId", pacienteId,
                "medicoId", medicoId,
                "disponibilidadId", disponibilidadId
        ));
        String responseJson = mockMvc.perform(post("/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String citaId = objectMapper.readTree(responseJson).get("id").asText();

        mockMvc.perform(get("/citas/{id}", citaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(citaId));
    }

    @Test
    void obtenerCita_retorna_404_para_id_inexistente() throws Exception {
        mockMvc.perform(get("/citas/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void reservarCita_retorna_422_para_body_invalido() throws Exception {
        mockMvc.perform(post("/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableEntity());
    }
}
