---
description: "Task list for US-01 · Reserva de Cita en Línea 24/7"
---

# Tasks: US-01 · Reserva de Cita en Línea 24/7

**Input**: Design documents from `specs/001-reserva-cita-online/`

**Prerequisites**: plan.md ✅ | spec.md ✅ | research.md ✅ | data-model.md ✅ | contracts/ ✅

**Tests**: Per Constitution Principle II (BDD Testing) — pruebas unitarias, de integración
y funcionales (Cucumber) son **OBLIGATORIAS**. Los test tasks se escriben **antes** de la
implementación (Red-Green-Refactor). No son opcionales.

**Organization**: Tasks agrupadas por historia de usuario para habilitar entrega incremental.

## Format: `[ID] [P?] [Story?] Description`

- **[P]**: Se puede ejecutar en paralelo (archivos diferentes, sin dependencias pendientes)
- **[Story]**: Historia de usuario asociada (US1 = P1, US2 = P2)
- Paths absolutos referenciados relativos al directorio raíz del proyecto

---

## Phase 1: Setup (Infraestructura compartida)

**Purpose**: Configurar el proyecto base con todas las dependencias y herramientas requeridas
por la Constitución antes de escribir cualquier código de negocio.

- [X] T001 Actualizar `build.gradle`: agregar plugin `org.openapi.generator` v7.13.0, dependencias Cucumber 7.23.0 (`cucumber-java`, `cucumber-spring`, `cucumber-junit-platform-engine`), Twilio SDK 10.6.4, y plugin `jacoco` con reglas de cobertura ≥ 80% línea+branch (global y por clase) enlazadas a la tarea `check`
- [X] T002 [P] Copiar `specs/001-reserva-cita-online/contracts/openapi.yml` a `src/main/resources/openapi/openapi.yml` como fuente de verdad del contrato API
- [X] T003 [P] Crear estructura de paquetes Clean Architecture en `src/main/java/org/ups/citasalud/`: `domain/model/`, `domain/exception/`, `application/port/in/`, `application/port/out/`, `application/usecase/`, `infrastructure/persistence/entity/`, `infrastructure/persistence/repository/`, `infrastructure/persistence/adapter/`, `infrastructure/notification/`, `interfaces/rest/mapper/`
- [X] T004 [P] Crear `src/main/resources/application.yml` con configuración H2 (`spring.datasource`), JPA (`spring.jpa.hibernate.ddl-auto=create-drop`), y bindings de variables de entorno Twilio (`TWILIO_ACCOUNT_SID`, `TWILIO_AUTH_TOKEN`, `TWILIO_WHATSAPP_FROM`)
- [X] T005 [P] Crear `src/test/resources/application-test.yml` con H2 en memoria y propiedad `notification.provider=mock` para deshabilitar llamadas reales a Twilio en tests

**Checkpoint**: Build compila sin errores → `./gradlew build -x test` pasa ✅

---

## Phase 2: Foundational (Prerequisitos bloqueantes)

**Purpose**: Crear las capas de dominio, puertos de aplicación, entidades JPA e infraestructura
base que todas las historias de usuario necesitan.

⚠️ **CRÍTICO**: Ningún trabajo de historia de usuario puede comenzar hasta completar esta fase.

- [X] T006 [P] Crear `src/main/java/org/ups/citasalud/domain/model/EstadoCita.java` — enum con valores `CONFIRMADA`, `CANCELADA`, `COMPLETADA`
- [X] T007 [P] Crear `src/main/java/org/ups/citasalud/domain/model/Especialidad.java` — enum con valores `MEDICINA_GENERAL`, `PEDIATRIA`, `CARDIOLOGIA`, `DERMATOLOGIA`, `GINECOLOGIA`, `OFTALMOLOGIA`, `TRAUMATOLOGIA`, `PSIQUIATRIA`
- [X] T008 [P] Crear `src/main/java/org/ups/citasalud/domain/exception/FranjaNoDisponibleException.java` — RuntimeException con mensaje y `disponibilidadId` como contexto
- [X] T009 [P] Crear `src/main/java/org/ups/citasalud/domain/exception/MedicoNotFoundException.java` — RuntimeException con `medicoId` como contexto
- [X] T010 [P] Crear `src/main/java/org/ups/citasalud/domain/model/Paciente.java` — entidad de dominio (sin anotaciones Jakarta) con campos: `id` (UUID), `nombre`, `apellido`, `telefonoWhatsApp`, `email`, `numeroDocumento`; constructor explícito con validación de invariantes
- [X] T011 [P] Crear `src/main/java/org/ups/citasalud/domain/model/Medico.java` — entidad de dominio con: `id` (UUID), `nombre`, `apellido`, `especialidad` (Especialidad enum), `activo` (boolean)
- [X] T012 [P] Crear `src/main/java/org/ups/citasalud/domain/model/Disponibilidad.java` — entidad de dominio con: `id` (UUID), `medicoId` (UUID), `fecha` (LocalDate), `horaInicio` (LocalTime), `horaFin` (LocalTime), `disponible` (boolean); método `marcarOcupada()` que pone `disponible=false` y valida que no esté ya ocupada
- [X] T013 [P] Crear `src/main/java/org/ups/citasalud/domain/model/Cita.java` — entidad de dominio con: `id` (UUID), `pacienteId`, `medicoId`, `disponibilidadId`, `fecha`, `horaInicio`, `horaFin`, `estado` (EstadoCita), `fechaCreacion` (LocalDateTime); y también `src/main/java/org/ups/citasalud/application/port/in/ReservarCitaCommand.java` — record/value object con campos `pacienteId` (UUID), `medicoId` (UUID), `disponibilidadId` (UUID) [FIX-U1]
- [X] T014 [P] Crear interfaces de puerto de entrada en `src/main/java/org/ups/citasalud/application/port/in/`: `ReservarCitaUseCase.java` (método `reservar(ReservarCitaCommand): Cita`), `ConsultarDisponibilidadUseCase.java` (método `consultar(UUID medicoId, LocalDate desde, LocalDate hasta): List<Disponibilidad>`), y `ListarMedicosUseCase.java` (método `listar(String especialidad, String nombre): List<Medico>`) [FIX-C2]
- [X] T015 [P] Crear interfaces de puerto de salida en `src/main/java/org/ups/citasalud/application/port/out/`: `CitaRepositoryPort.java`, `DisponibilidadRepositoryPort.java`, `MedicoRepositoryPort.java` (agregar método `findByEspecialidadAndNombre(String especialidad, String nombre)`), `NotificacionPort.java`, y `PacienteRepositoryPort.java` (método `findById(UUID id): Optional<Paciente>`); cada una con los métodos mínimos necesarios para los casos de uso [FIX-C3]
- [X] T016 [P] Crear entidades JPA en `src/main/java/org/ups/citasalud/infrastructure/persistence/entity/`: `PacienteJpaEntity.java`, `MedicoJpaEntity.java`, `CitaJpaEntity.java`, `DisponibilidadJpaEntity.java` (esta última con campo `@Version private Long version` para optimistic locking)
- [X] T017 Crear repositorios Spring Data JPA en `src/main/java/org/ups/citasalud/infrastructure/persistence/repository/`: `CitaJpaRepository.java`, `MedicoJpaRepository.java`, `DisponibilidadJpaRepository.java` — interfaces que extienden `JpaRepository`; incluir método `findByMedicoIdAndFechaBetween` en `DisponibilidadJpaRepository` (depende T016)
- [X] T018 Ejecutar `./gradlew openApiGenerate` para generar interfaces de controller desde `src/main/resources/openapi/openapi.yml` en `build/generated/sources/openapi/` (depende T001, T002)
- [X] T019 [P] Crear infraestructura de tests Cucumber: `CucumberRunnerIT.java` en `src/test/java/org/ups/citasalud/bdd/CucumberRunnerIT.java` (anotado con `@Suite`, `@IncludeEngines("cucumber")`, `@ConfigurationParameter`) y `CucumberSpringConfiguration.java` con `@CucumberContextConfiguration` + `@SpringBootTest`
- [X] T020 [P] Crear `src/main/java/org/ups/citasalud/interfaces/rest/GlobalExceptionHandlerAdvice.java` — `@RestControllerAdvice` que mapea: `FranjaNoDisponibleException` → HTTP 409 `FRANJA_NO_DISPONIBLE`, `MedicoNotFoundException` → HTTP 404, `MethodArgumentNotValidException` → HTTP 422, `Exception` genérica → HTTP 500
- [X] T021 [P] Crear `src/main/java/org/ups/citasalud/infrastructure/persistence/DataInitializer.java` — `@Component` con `@PostConstruct` que carga en H2 fixtures de prueba: 3 médicos, 2 pacientes, y 10 disponibilidades (mix de libres y ocupadas) para los próximos 30 días; activo solo en perfil `test` o `dev`

**Checkpoint**: Fase Foundational completa — se puede iniciar cualquier historia de usuario ✅

---

## Phase 3: User Story 1 — Reserva exitosa de cita en cualquier horario (Priority: P1) 🎯 MVP

**Goal**: El paciente puede listar médicos, consultar disponibilidad y reservar una cita;
el sistema confirma la reserva y envía notificación WhatsApp.

**Independent Test**: Ejecutar `./gradlew test --tests "*CitaControllerIT*"` y el escenario
Cucumber en `reserva_exitosa.feature`; debe retornar HTTP 201 con estado `CONFIRMADA`.

### Tests para US-1 (OBLIGATORIO — Constitución Principio II) ⚠️

> **Escribir PRIMERO; verificar que FALLAN antes de implementar (BDD Red-Green-Refactor)**

- [X] T022 [P] [US1] Crear `src/test/resources/features/reserva_exitosa.feature` — archivo Gherkin con los dos escenarios de spec.md US-1: (a) reserva exitosa fuera de horario + confirmación WhatsApp, (b) listar solo médicos con disponibilidad libre en los próximos 30 días
- [X] T023 [P] [US1] Crear `src/test/java/org/ups/citasalud/domain/model/CitaTest.java` — tests unitarios para `Cita`: creación válida, estado inicial `CONFIRMADA`, inmutabilidad de `id` y `fechaCreacion`
- [X] T024 [P] [US1] Crear `src/test/java/org/ups/citasalud/domain/model/DisponibilidadTest.java` — tests unitarios para `Disponibilidad`: `marcarOcupada()` cambia `disponible=false`, segunda llamada lanza `FranjaNoDisponibleException`
- [X] T025 [P] [US1] Crear `src/test/java/org/ups/citasalud/application/usecase/ConsultarDisponibilidadUseCaseImplTest.java` — tests unitarios con puertos mockeados: retorna lista filtrada por rango de fechas, retorna lista vacía cuando médico no tiene disponibilidad, lanza `MedicoNotFoundException` cuando médico no existe
- [X] T026 [P] [US1] Crear `src/test/java/org/ups/citasalud/application/usecase/ReservarCitaUseCaseImplTest.java` — tests unitarios con puertos mockeados: reserva exitosa marca disponibilidad como ocupada, guarda la cita, llama al puerto de notificación con datos correctos
- [X] T027 [P] [US1] Crear `src/test/java/org/ups/citasalud/infrastructure/persistence/DisponibilidadRepositoryAdapterIT.java` — test de integración `@DataJpaTest` sobre H2: `findByMedicoIdAndFechaBetween` retorna solo franjas en rango, `save` persiste correctamente
- [X] T028 [P] [US1] Crear `src/test/java/org/ups/citasalud/infrastructure/persistence/CitaRepositoryAdapterIT.java` — test de integración `@DataJpaTest` sobre H2: guardar cita, buscar por id
- [X] T029 [P] [US1] Crear `src/test/java/org/ups/citasalud/interfaces/rest/MedicoControllerIT.java` — test de integración `@SpringBootTest` + `MockMvc`: `GET /api/v1/medicos` retorna 200 + lista; `GET /api/v1/medicos/{id}/disponibilidad` retorna 200 + franjas con campo `disponible`
- [X] T030 [P] [US1] Agregar en `src/test/java/org/ups/citasalud/interfaces/rest/CitaControllerIT.java` el escenario happy path: `POST /api/v1/citas` con body válido retorna 201 + `CitaResponse` con `estado: CONFIRMADA`
- [X] T031 [US1] Crear `src/test/java/org/ups/citasalud/bdd/steps/ReservaCitaSteps.java` — implementación de los steps Cucumber de `reserva_exitosa.feature` usando `MockMvc`; inyectar `WebApplicationContext` (depende T022, T019)

### Implementación para US-1

- [X] T032 [P] [US1] Implementar `src/main/java/org/ups/citasalud/application/usecase/ConsultarDisponibilidadUseCaseImpl.java` — llama `MedicoRepositoryPort.findById` (lanza `MedicoNotFoundException` si no existe), luego `DisponibilidadRepositoryPort.findByMedicoAndDateRange`; y `src/main/java/org/ups/citasalud/application/usecase/ListarMedicosUseCaseImpl.java` — llama `MedicoRepositoryPort.findByEspecialidadAndNombre(especialidad, nombre)` retornando lista (vacía si no hay coincidencias) [FIX-C2]
- [X] T033 [P] [US1] Implementar `src/main/java/org/ups/citasalud/infrastructure/persistence/adapter/MedicoRepositoryAdapter.java` — implementa `MedicoRepositoryPort`; delega en `MedicoJpaRepository`; agrega método `findByEspecialidadAndNombre` con query JPQL `LOWER(nombre) LIKE %:nombre%`; mapea JPA entity ↔ domain entity [FIX-C2]; y `src/main/java/org/ups/citasalud/infrastructure/persistence/adapter/PacienteRepositoryAdapter.java` — implementa `PacienteRepositoryPort`; delega en `PacienteJpaRepository.findById`; mapea JPA entity ↔ domain entity [FIX-C3]
- [X] T034 [P] [US1] Implementar `src/main/java/org/ups/citasalud/infrastructure/persistence/adapter/DisponibilidadRepositoryAdapter.java` — implementa `DisponibilidadRepositoryPort`; delega en `DisponibilidadJpaRepository`; mapea JPA entity ↔ domain entity
- [X] T035 [P] [US1] Implementar `src/main/java/org/ups/citasalud/infrastructure/persistence/adapter/CitaRepositoryAdapter.java` — implementa `CitaRepositoryPort`; guarda y recupera `Cita`; mapea JPA entity ↔ domain entity
- [X] T036 [P] [US1] Implementar `src/main/java/org/ups/citasalud/infrastructure/notification/TwilioWhatsAppAdapter.java` — implementa `NotificacionPort`; usa Twilio SDK para enviar mensaje WhatsApp al `telefonoWhatsApp` del paciente; si `notification.provider=mock` (application-test.yml) solo hace log en consola
- [X] T037 [US1] Implementar `src/main/java/org/ups/citasalud/application/usecase/ReservarCitaUseCaseImpl.java` — flujo: (1) verificar franja existe y está disponible via `DisponibilidadRepositoryPort.findById`, (2) llamar `disponibilidad.marcarOcupada()`, (3) guardar `Disponibilidad` actualizada, (4) crear y guardar `Cita`, (5) obtener `Paciente` via `PacienteRepositoryPort.findById(command.pacienteId())`, (6) llamar `NotificacionPort.enviar(paciente.getTelefonoWhatsApp(), citaConfirmada)` (depende T033, T034, T035, T036) [FIX-C3]
- [X] T038 [P] [US1] Implementar `src/main/java/org/ups/citasalud/interfaces/rest/mapper/CitaRestMapper.java` — mapeador entre domain entities (`Cita`, `Medico`, `Paciente`, `Disponibilidad`) y DTOs generados por openapi-generator (`CitaResponse`, `MedicoResponse`, `FranjaHorariaResponse`)
- [X] T039 [US1] Implementar `src/main/java/org/ups/citasalud/interfaces/rest/MedicoController.java` — implementa la interfaz generada `MedicosApi`; delega `listarMedicos(especialidad, nombre)` en `ListarMedicosUseCase.listar(especialidad, nombre)`; delega `consultarDisponibilidad` en `ConsultarDisponibilidadUseCase.consultar(medicoId, desde, hasta)`; usa `CitaRestMapper` (depende T032, T033, T038) [FIX-C2]
- [X] T040 [US1] Implementar `src/main/java/org/ups/citasalud/interfaces/rest/CitaController.java` — implementa la interfaz generada `CitasApi`; delega `reservarCita` en `ReservarCitaUseCase`, `obtenerCita` en `CitaRepositoryPort`; usa `CitaRestMapper` (depende T037, T038)

**Checkpoint**: `./gradlew test` pasa; US-1 reserva exitosa es funcional e independientemente testeable ✅

---

## Phase 4: User Story 2 — Manejo de franja horaria no disponible (Priority: P2)

**Goal**: El sistema detecta y comunica correctamente cuando una franja ya está ocupada,
incluyendo colisiones por concurrencia simultánea.

**Independent Test**: Ejecutar el escenario Cucumber `franja_no_disponible.feature` y
`CitaControllerIT` con escenario 409; ambos deben pasar independientemente de US-1.

### Tests para US-2 (OBLIGATORIO — Constitución Principio II) ⚠️

> **Escribir PRIMERO; verificar que FALLAN antes de implementar**

- [X] T041 [P] [US2] Crear `src/test/resources/features/franja_no_disponible.feature` — archivo Gherkin con los dos escenarios de spec.md US-2: (a) franja ya ocupada → muestra no disponible + invita a elegir otra, (b) dos pacientes simultáneos → solo uno reserva exitosamente
- [X] T042 [P] [US2] Agregar en `src/test/java/org/ups/citasalud/application/usecase/ReservarCitaUseCaseImplTest.java` escenarios de error: franja marcada `disponible=false` → lanza `FranjaNoDisponibleException`; colisión de optimistic lock → mismo resultado
- [X] T043 [P] [US2] Agregar en `src/test/java/org/ups/citasalud/interfaces/rest/CitaControllerIT.java` escenario sad path: `POST /api/v1/citas` con `disponibilidadId` ya ocupado retorna 409 + `ErrorResponse` con `codigo: FRANJA_NO_DISPONIBLE`
- [X] T044 [P] [US2] Crear `src/test/java/org/ups/citasalud/infrastructure/persistence/DisponibilidadConcurrencyIT.java` — test de integración que simula dos threads reservando la misma franja simultáneamente; verifica que solo una reserva tiene éxito y la otra lanza `FranjaNoDisponibleException`
- [X] T045 [US2] Crear `src/test/java/org/ups/citasalud/bdd/steps/DisponibilidadSteps.java` — implementación de los steps Cucumber de `franja_no_disponible.feature` usando `MockMvc` (depende T041, T019)

### Implementación para US-2

- [X] T046 [P] [US2] Actualizar `DisponibilidadRepositoryAdapter.java`: en el método `save()` capturar `OptimisticLockingFailureException` de Spring y relanzar como `FranjaNoDisponibleException` del dominio (esto hace que la lógica del caso de uso sea automáticamente correcta para concurrencia)
- [X] T047 [US2] Verificar que `GlobalExceptionHandlerAdvice.java` mapea correctamente `FranjaNoDisponibleException` → HTTP 409 con `ErrorResponse{codigo:"FRANJA_NO_DISPONIBLE", mensaje:"La franja horaria seleccionada ya no está disponible. Por favor elige otra."}` (depende T046, T020)

**Checkpoint**: US-1 y US-2 son independientemente funcionales y testeables ✅

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Validaciones de calidad transversales que afectan todas las historias.

- [X] T048 [P] Ejecutar `./gradlew test jacocoTestReport jacocoTestCoverageVerification` — verificar que cobertura de línea+branch ≥ 80% por clase y global; el reporte HTML en `build/reports/jacoco/test/html/index.html` debe mostrar cobertura ≥ 80%
- [X] T049 [P] Ejecutar `./gradlew test --tests "*.CucumberRunnerIT"` — verificar que los 4 escenarios Gherkin (2 por feature) pasan completamente en modo integración end-to-end
- [X] T050 [P] Ejecutar `./gradlew bootRun` y seguir los pasos de `specs/001-reserva-cita-online/quickstart.md` para validación manual del golden path (listar médicos → consultar disponibilidad → reservar → verificar 409 en segunda reserva)
- [X] T051 Revisar que ninguna clase en `domain/` o `application/` importe `jakarta.*` ni `org.springframework.*` — ejecutar `grep -r "import jakarta\|import org.springframework" src/main/java/org/ups/citasalud/domain/ src/main/java/org/ups/citasalud/application/` y confirmar resultado vacío

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias — puede comenzar inmediatamente
- **Foundational (Phase 2)**: Depende de que Phase 1 compile (`./gradlew build -x test`) — **BLOQUEA todas las historias**
- **US-1 (Phase 3)**: Depende de Foundational completo — tests primero, luego implementación
- **US-2 (Phase 4)**: Depende de US-1 completo — comparte infraestructura de adapters
- **Polish (Phase N)**: Depende de que US-1 y US-2 estén completos

### User Story Dependencies

- **US-1 (P1)**: Puede comenzar al terminar Foundational. Sin dependencias de otras historias.
- **US-2 (P2)**: Puede comenzar al terminar Foundational. Reutiliza adapters de US-1 (T033-T035); en equipo, puede trabajarse en paralelo sobre archivos distintos.

### Within Each User Story

1. Tests (OBLIGATORIOS per Principio II) escritos y **fallando** ← PRIMERO
2. Domain entities y enums del dominio
3. Use case implementations (dependen de los ports)
4. Infrastructure adapters (implementan los ports)
5. Controller implementations (implementan las API interfaces generadas)
6. Verificar que todos los tests pasan ← ÚLTIMO

### Parallel Opportunities

- T002–T005: todos en paralelo (archivos independientes)
- T006–T015: todos en paralelo (clases independientes)
- T022–T030: todos en paralelo (archivos de test independientes)
- T032–T036: todos en paralelo (adapters e implementaciones independientes)
- T041–T044: todos en paralelo
- T048–T050: todos en paralelo

---

## Parallel Example: User Story 1

```bash
# Lanzar todos los tests de US-1 en paralelo (fallarán al inicio — comportamiento esperado):
Task T022: Crear features/reserva_exitosa.feature
Task T023: Crear CitaTest.java
Task T024: Crear DisponibilidadTest.java
Task T025: Crear ConsultarDisponibilidadUseCaseImplTest.java
Task T026: Crear ReservarCitaUseCaseImplTest.java
Task T027: Crear DisponibilidadRepositoryAdapterIT.java
Task T028: Crear CitaRepositoryAdapterIT.java
Task T029: Crear MedicoControllerIT.java
Task T030: Crear CitaControllerIT.java (happy path)

# Confirmar que TODOS fallan:
./gradlew test  # Expected: BUILD FAILED (Red ✅)

# Luego lanzar adapters en paralelo:
Task T033: Implementar MedicoRepositoryAdapter.java
Task T034: Implementar DisponibilidadRepositoryAdapter.java
Task T035: Implementar CitaRepositoryAdapter.java
Task T036: Implementar TwilioWhatsAppAdapter.java

# Luego implementar use case (depende T034, T035, T036):
Task T037: Implementar ReservarCitaUseCaseImpl.java

# Luego controllers:
./gradlew test  # Expected: BUILD SUCCESS (Green ✅)
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Completar Phase 1: Setup
2. Completar Phase 2: Foundational (**CRÍTICO** — bloquea todo)
3. Completar Phase 3: US-1 (tests primero → implementación)
4. **PARAR Y VALIDAR**: `./gradlew test` verde + quickstart.md manual
5. Desplegar/demo como MVP

### Incremental Delivery

1. Setup + Foundational → base lista
2. US-1 → demo de reserva exitosa (MVP completo de la épica E-01)
3. US-2 → robustez ante concurrencia
4. Polish → cobertura y validación final

### Parallel Team Strategy

Con 2+ desarrolladores (después de Phase 2 completa):

- Dev A: T022–T031 (tests US-1) → T032–T040 (impl US-1)
- Dev B: T041–T045 (tests US-2) → T046–T047 (impl US-2)
- Dev B puede comenzar US-2 tests en paralelo con Dev A implementando US-1 adapters

---

## Notes

- `[P]` = archivos distintos, sin dependencias pendientes
- `[US1]`/`[US2]` mapea la tarea a la historia de usuario para trazabilidad
- Los tests Cucumber usan `MockMvc` (no servidor real) para velocidad y determinismo
- Los tests de integración usan H2 en memoria; no se requiere Docker para el MVP
- `DisponibilidadJpaEntity.@Version` es el único mecanismo anti-doble-agendamiento — no agregar locks adicionales (YAGNI)
- Las clases generadas por `openapi-generator` en `build/generated/sources/openapi/` **nunca** se editan manualmente
- Commit sugerido después de cada checkpoint de fase
