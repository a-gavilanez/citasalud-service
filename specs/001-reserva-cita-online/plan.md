# Implementation Plan: US-01 · Reserva de Cita en Línea 24/7

**Branch**: `001-reserva-cita-online` | **Date**: 2026-07-05 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/001-reserva-cita-online/spec.md`

---

## Summary

Implementar el flujo completo de reserva de cita médica en línea 24/7 para el servicio
`citasalud-service`. El paciente autenticado selecciona un médico, consulta su disponibilidad
y confirma una franja horaria libre; el sistema registra la cita con estado `CONFIRMADA` y
envía una notificación de confirmación por WhatsApp. Las franjas ya ocupadas se muestran como
no disponibles y el sistema previene el doble agendamiento mediante optimistic locking.

Tech approach: Java 17 + Spring Boot 4.1.0 + Gradle, Clean Architecture (4 capas),
API-first con `openapi-generator` Gradle plugin, BDD con Cucumber 7.x, JaCoCo ≥ 80%.

---

## Technical Context

**Language/Version**: Java 17 (toolchain declarado en `build.gradle`)

**Build Tool**: Gradle 9.6.0 (wrapper incluido en el repositorio)

**Primary Dependencies**:
- Spring Boot 4.1.0 (WebMVC, Spring Data JPA, Lombok)
- Cucumber 7.23.0 (cucumber-java, cucumber-spring, cucumber-junit-platform-engine)
- Twilio SDK 10.6.4 (WhatsApp notifications)
- openapi-generator Gradle plugin 7.13.0 (API-first code generation)
- JaCoCo plugin (built-in Gradle)

**Storage**: H2 in-memory (tests + desarrollo local); PostgreSQL (producción, fuera del alcance de v1)

**Testing**: JUnit 5 + Mockito + Cucumber 7.x + Spring Boot Test (`@SpringBootTest`)

**Target Platform**: Linux server (JVM 17+), REST service, puerto 8080

**Project Type**: Web service (REST API — microservicio)

**Performance Goals**: Respuesta de `POST /citas` ≤ 500 ms p95 bajo carga normal; disponibilidad 24/7

**Constraints**: Doble agendamiento debe ser imposible incluso con concurrencia;
notificación WhatsApp en ≤ 2 minutos tras confirmación

**Scale/Scope**: MVP para un único tenant/clínica; hasta ~1.000 citas/día en v1

---

## Constitution Check

*GATE: Evaluado post-research y post-diseño.*

| # | Principio | Verificación | Estado |
|---|-----------|--------------|--------|
| I | Clean Architecture | Paquetes `domain / application / infrastructure / interfaces` definidos sin dependencias hacia afuera. Ninguna clase en `domain` o `application` importa `jakarta.*` ni Spring. | ✅ |
| II | BDD Testing | Tests unitarios (JUnit5+Mockito), integración (`@SpringBootTest`+H2) y funcionales (Cucumber `.feature` files) planificados antes de implementación. Tareas de test son las primeras en cada fase. | ✅ |
| III | SOLID / YAGNI / DRY | Interfaces de puerto separadas por responsabilidad (ISP+DIP): `ListarMedicosUseCase` separado de `ConsultarDisponibilidadUseCase` (SRP). `PacienteRepositoryPort` añadido para DIP. Sin abstracciones especulativas. | ✅ |
| IV | API First | `openapi.yml` creado en `specs/001-reserva-cita-online/contracts/` y copiado a `src/main/resources/openapi/` antes de cualquier controller. `openapi-generator` Gradle plugin 7.13.0 configurado; controllers generados, no escritos a mano. | ✅ |
| V | Coverage Gates | JaCoCo configurado con reglas ≥ 80% línea + branch por clase y global; `jacocoTestCoverageVerification` enlazado a `check`; fuentes generadas excluidas. | ✅ |

---

## Project Structure

### Documentation (this feature)

```text
specs/001-reserva-cita-online/
├── plan.md              ← este archivo
├── spec.md              ← especificación funcional
├── research.md          ← decisiones técnicas documentadas
├── data-model.md        ← entidades de dominio y relaciones
├── quickstart.md        ← guía de validación end-to-end
├── contracts/
│   └── openapi.yml      ← contrato OpenAPI 3.0.3 (fuente de verdad)
└── tasks.md             ← generado por /speckit-tasks
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── java/org/ups/citasalud/
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   ├── Cita.java
│   │   │   │   ├── Medico.java
│   │   │   │   ├── Paciente.java
│   │   │   │   ├── Disponibilidad.java
│   │   │   │   ├── EstadoCita.java          (enum)
│   │   │   │   └── Especialidad.java        (enum)
│   │   │   └── exception/
│   │   │       ├── FranjaNoDisponibleException.java
│   │   │       └── MedicoNotFoundException.java
│   │   ├── application/
│   │   │   ├── port/
│   │   │   │   ├── in/
│   │   │   │   │   ├── ReservarCitaUseCase.java         (interface)
│   │   │   │   │   ├── ReservarCitaCommand.java         (record/value object) [FIX-U1]
│   │   │   │   │   ├── ConsultarDisponibilidadUseCase.java (interface)
│   │   │   │   │   └── ListarMedicosUseCase.java        (interface) [FIX-C2]
│   │   │   │   └── out/
│   │   │   │       ├── CitaRepositoryPort.java          (interface)
│   │   │   │       ├── DisponibilidadRepositoryPort.java (interface)
│   │   │   │       ├── MedicoRepositoryPort.java        (interface)
│   │   │   │       ├── PacienteRepositoryPort.java      (interface) [FIX-C3]
│   │   │   │       └── NotificacionPort.java            (interface)
│   │   │   └── usecase/
│   │   │       ├── ReservarCitaUseCaseImpl.java
│   │   │       ├── ConsultarDisponibilidadUseCaseImpl.java
│   │   │       └── ListarMedicosUseCaseImpl.java        [FIX-C2]
│   │   ├── infrastructure/
│   │   │   ├── persistence/
│   │   │   │   ├── entity/
│   │   │   │   │   ├── CitaJpaEntity.java
│   │   │   │   │   ├── MedicoJpaEntity.java
│   │   │   │   │   ├── PacienteJpaEntity.java
│   │   │   │   │   └── DisponibilidadJpaEntity.java     (@Version para optimistic lock)
│   │   │   │   ├── repository/
│   │   │   │   │   ├── CitaJpaRepository.java
│   │   │   │   │   ├── MedicoJpaRepository.java
│   │   │   │   │   └── DisponibilidadJpaRepository.java
│   │   │   │   └── adapter/
│   │   │   │       ├── CitaRepositoryAdapter.java
│   │   │   │       ├── MedicoRepositoryAdapter.java
│   │   │   │       ├── PacienteRepositoryAdapter.java   [FIX-C3]
│   │   │   │       └── DisponibilidadRepositoryAdapter.java
│   │   │   └── notification/
│   │   │       └── TwilioWhatsAppAdapter.java           (implements NotificacionPort)
│   │   └── interfaces/
│   │       └── rest/
│   │           ├── CitaController.java                  (implements generated API interface)
│   │           ├── MedicoController.java                (implements generated API interface)
│   │           └── mapper/
│   │               └── CitaRestMapper.java
│   └── resources/
│       ├── openapi/
│       │   └── openapi.yml                              (copiado desde contracts/)
│       └── application.yml
└── test/
    ├── java/org/ups/citasalud/
    │   ├── domain/model/
    │   │   ├── CitaTest.java                            (unit)
    │   │   └── DisponibilidadTest.java                  (unit)
    │   ├── application/usecase/
    │   │   ├── ReservarCitaUseCaseImplTest.java         (unit — mock ports)
    │   │   └── ConsultarDisponibilidadUseCaseImplTest.java (unit)
    │   ├── infrastructure/persistence/
    │   │   ├── CitaRepositoryAdapterIT.java             (integration — H2)
    │   │   └── DisponibilidadRepositoryAdapterIT.java   (integration — H2)
    │   ├── interfaces/rest/
    │   │   └── CitaControllerIT.java                    (integration — @SpringBootTest)
    │   └── bdd/
    │       ├── CucumberRunnerIT.java                    (Cucumber test runner)
    │       └── steps/
    │           ├── ReservaCitaSteps.java
    │           └── DisponibilidadSteps.java
    └── resources/
        └── features/
            ├── reserva_exitosa.feature                  (US-01 happy path)
            └── franja_no_disponible.feature             (US-01 sad path)

build.gradle                                             (plugins + dependencies actualizados)
```

**Structure Decision**: Single-project layout (Option 1) adaptado a Clean Architecture
de 4 capas. Un solo módulo Gradle; sin sub-proyectos para v1 (YAGNI).

---

## Complexity Tracking

> No hay violaciones de la Constitución en este diseño.
> No se requiere tabla de justificación.
