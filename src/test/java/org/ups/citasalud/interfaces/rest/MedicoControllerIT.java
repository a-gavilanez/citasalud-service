package org.ups.citasalud.interfaces.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.ups.citasalud.infrastructure.persistence.entity.DisponibilidadJpaEntity;
import org.ups.citasalud.infrastructure.persistence.entity.MedicoJpaEntity;
import org.ups.citasalud.infrastructure.persistence.repository.CitaJpaRepository;
import org.ups.citasalud.infrastructure.persistence.repository.DisponibilidadJpaRepository;
import org.ups.citasalud.infrastructure.persistence.repository.MedicoJpaRepository;
import org.ups.citasalud.infrastructure.persistence.repository.PacienteJpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MedicoControllerIT {

    @Autowired MockMvc mockMvc;
    @Autowired MedicoJpaRepository medicoRepo;
    @Autowired DisponibilidadJpaRepository disponibilidadRepo;
    @Autowired CitaJpaRepository citaRepo;
    @Autowired PacienteJpaRepository pacienteRepo;

    private UUID medicoId;

    @BeforeEach
    void setUp() {
        citaRepo.deleteAll();
        disponibilidadRepo.deleteAll();
        medicoRepo.deleteAll();
        pacienteRepo.deleteAll();

        medicoId = medicoRepo.save(MedicoJpaEntity.builder()
                .nombre("Carlos").apellido("Ramirez")
                .especialidad("MEDICINA_GENERAL").activo(true).build()).getId();

        disponibilidadRepo.save(DisponibilidadJpaEntity.builder()
                .medicoId(medicoId)
                .fecha(LocalDate.now().plusDays(1))
                .horaInicio(LocalTime.of(9, 0))
                .horaFin(LocalTime.of(9, 30))
                .disponible(true)
                .version(0L).build());
    }

    @Test
    void listarMedicos_retorna_200_con_lista() throws Exception {
        mockMvc.perform(get("/medicos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Carlos"));
    }

    @Test
    void listarMedicos_con_filtro_especialidad_retorna_200() throws Exception {
        mockMvc.perform(get("/medicos").param("especialidad", "MEDICINA_GENERAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].especialidad").value("MEDICINA_GENERAL"));
    }

    @Test
    void consultarDisponibilidad_con_fechas_retorna_200() throws Exception {
        mockMvc.perform(get("/medicos/{id}/disponibilidad", medicoId)
                        .param("fechaDesde", LocalDate.now().plusDays(1).toString())
                        .param("fechaHasta", LocalDate.now().plusDays(7).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.franjas").isArray());
    }

    @Test
    void consultarDisponibilidad_sin_fechas_usa_defaults() throws Exception {
        mockMvc.perform(get("/medicos/{id}/disponibilidad", medicoId))
                .andExpect(status().isOk());
    }

    @Test
    void consultarDisponibilidad_medico_sin_franjas_retorna_lista_vacia() throws Exception {
        disponibilidadRepo.deleteAll();
        mockMvc.perform(get("/medicos/{id}/disponibilidad", medicoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.franjas").isEmpty());
    }
}
