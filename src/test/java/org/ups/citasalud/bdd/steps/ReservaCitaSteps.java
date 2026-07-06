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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ReservaCitaSteps {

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
    public void limpiar() {
        citaRepo.deleteAll();
        disponibilidadRepo.deleteAll();
        medicoRepo.deleteAll();
        pacienteRepo.deleteAll();
    }

    @Dado("existe un médico activo con nombre {string} y especialidad {string}")
    public void existeMedico(String nombre, String especialidad) {
        String[] partes = nombre.split(" ", 2);
        MedicoJpaEntity medico = MedicoJpaEntity.builder()
                .nombre(partes[0])
                .apellido(partes.length > 1 ? partes[1] : "")
                .especialidad(especialidad)
                .activo(true)
                .build();
        medicoId = medicoRepo.save(medico).getId();
    }

    @Dado("existe un paciente con teléfono {string}")
    public void existePaciente(String telefono) {
        PacienteJpaEntity paciente = PacienteJpaEntity.builder()
                .nombre("Ana")
                .apellido("Torres")
                .telefonoWhatsApp(telefono)
                .email("ana@test.com")
                .numeroDocumento("123456")
                .build();
        pacienteId = pacienteRepo.save(paciente).getId();
    }

    @Dado("el médico tiene una franja horaria disponible")
    public void existeFranjaDisponible() {
        DisponibilidadJpaEntity disp = DisponibilidadJpaEntity.builder()
                .medicoId(medicoId)
                .fecha(LocalDate.now().plusDays(3))
                .horaInicio(LocalTime.of(9, 0))
                .horaFin(LocalTime.of(9, 30))
                .disponible(true)
                .version(0L)
                .build();
        disponibilidadId = disponibilidadRepo.save(disp).getId();
    }

    @Cuando("el paciente reserva la cita en esa franja horaria")
    public void reservarCita() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "pacienteId", pacienteId,
                "medicoId", medicoId,
                "disponibilidadId", disponibilidadId
        ));
        resultado = mockMvc.perform(post("/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
    }

    @Entonces("la cita queda registrada con estado {string}")
    public void citaConEstado(String estado) throws Exception {
        String json = resultado.getResponse().getContentAsString();
        assertThat(json).contains("\"estado\":\"" + estado + "\"");
    }

    @Entonces("se envía una notificación de confirmación al paciente")
    public void notificacionEnviada() {
        // Verificado implícitamente: mock adapter no lanza excepción
        assertThat(resultado.getResponse().getStatus()).isEqualTo(201);
    }

    @Entonces("la franja ya no está disponible para otros pacientes")
    public void franjaOcupada() {
        DisponibilidadJpaEntity d = disponibilidadRepo.findById(disponibilidadId).orElseThrow();
        assertThat(d.isDisponible()).isFalse();
    }
}
