package org.ups.citasalud.infrastructure.persistence;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DisponibilidadConcurrencyIT {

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
                .nombre("Doctor").apellido("Test")
                .especialidad("MEDICINA_GENERAL").activo(true).build()).getId();

        pacienteId = pacienteRepo.save(PacienteJpaEntity.builder()
                .nombre("Paciente").apellido("Test")
                .telefonoWhatsApp("+573009999999")
                .email("paciente@test.com").numeroDocumento("999999").build()).getId();

        disponibilidadId = disponibilidadRepo.save(DisponibilidadJpaEntity.builder()
                .medicoId(medicoId)
                .fecha(LocalDate.now().plusDays(1))
                .horaInicio(LocalTime.of(11, 0))
                .horaFin(LocalTime.of(11, 30))
                .disponible(true)
                .version(0L).build()).getId();
    }

    @Test
    void solo_una_reserva_concurrente_debe_tener_exito() throws Exception {
        int threads = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger exitosos = new AtomicInteger(0);
        AtomicInteger conflictos = new AtomicInteger(0);
        List<Future<?>> futures = new ArrayList<>();

        String body = objectMapper.writeValueAsString(Map.of(
                "pacienteId", pacienteId,
                "medicoId", medicoId,
                "disponibilidadId", disponibilidadId
        ));

        for (int i = 0; i < threads; i++) {
            futures.add(executor.submit(() -> {
                try {
                    latch.await();
                    var result = mockMvc.perform(post("/citas")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(body))
                            .andReturn();
                    int status = result.getResponse().getStatus();
                    if (status == 201) exitosos.incrementAndGet();
                    else if (status == 409) conflictos.incrementAndGet();
                } catch (Exception e) {
                    conflictos.incrementAndGet();
                }
            }));
        }

        latch.countDown();
        for (Future<?> f : futures) f.get(5, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(exitosos.get()).isEqualTo(1);
        assertThat(conflictos.get()).isEqualTo(threads - 1);
        assertThat(citaRepo.count()).isEqualTo(1);
    }
}
