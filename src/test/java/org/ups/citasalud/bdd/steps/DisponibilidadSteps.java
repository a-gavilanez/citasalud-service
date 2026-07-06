package org.ups.citasalud.bdd.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class DisponibilidadSteps {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private MedicoJpaRepository medicoRepo;
    @Autowired
    private PacienteJpaRepository pacienteRepo;
    @Autowired
    private DisponibilidadJpaRepository disponibilidadRepo;
    @Autowired
    private CitaJpaRepository citaRepo;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private UUID medicoId;
    private UUID pacienteId;
    private UUID disponibilidadId;
    private MvcResult resultado;

    @Before
    public void setUp() {
        citaRepo.deleteAll();
        disponibilidadRepo.deleteAll();
        medicoRepo.deleteAll();
        pacienteRepo.deleteAll();
    }

    @Dado("el médico tiene una franja horaria ya ocupada")
    public void existeFranjaOcupada() {
        // medicoId y pacienteId inyectados desde pasos del Background (misma clase de contexto)
        // Buscamos el medico guardado en este escenario
        medicoId = medicoRepo.findAll().stream().findFirst()
                .map(MedicoJpaEntity::getId).orElseThrow();
        pacienteId = pacienteRepo.findAll().stream().findFirst()
                .map(PacienteJpaEntity::getId).orElseThrow();

        DisponibilidadJpaEntity disp = DisponibilidadJpaEntity.builder()
                .medicoId(medicoId)
                .fecha(LocalDate.now().plusDays(3))
                .horaInicio(LocalTime.of(10, 0))
                .horaFin(LocalTime.of(10, 30))
                .disponible(false)
                .version(0L)
                .build();
        disponibilidadId = disponibilidadRepo.save(disp).getId();
    }

    @Cuando("el paciente intenta reservar esa franja ocupada")
    public void intentarReservar() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "pacienteId", pacienteId,
                "medicoId", medicoId,
                "disponibilidadId", disponibilidadId
        ));
        resultado = mockMvc.perform(post("/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();
    }

    @Entonces("el sistema responde con error de conflicto")
    public void errorConflicto() {
        assertThat(resultado.getResponse().getStatus()).isEqualTo(409);
    }

    @Entonces("el mensaje de error contiene el código {string}")
    public void codigoError(String codigo) throws Exception {
        String json = resultado.getResponse().getContentAsString();
        assertThat(json).contains("\"codigo\":\"" + codigo + "\"");
    }
}
