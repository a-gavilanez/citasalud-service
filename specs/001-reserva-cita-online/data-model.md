# Data Model: US-01 · Reserva de Cita en Línea 24/7

**Feature**: `specs/001-reserva-cita-online`
**Date**: 2026-07-05

---

## Domain Entities

### Paciente

Persona registrada que puede reservar citas médicas.

| Campo | Tipo | Restricciones |
|-------|------|---------------|
| `id` | UUID | PK, inmutable, generado por el sistema |
| `nombre` | String | Obligatorio, 1–100 chars |
| `apellido` | String | Obligatorio, 1–100 chars |
| `telefonoWhatsApp` | String | Obligatorio, formato E.164 (`+57XXXXXXXXXX`), único |
| `email` | String | Obligatorio, formato email válido, único |
| `numeroDocumento` | String | Obligatorio, único |

---

### Medico

Profesional de salud con agenda configurable.

| Campo | Tipo | Restricciones |
|-------|------|---------------|
| `id` | UUID | PK, inmutable |
| `nombre` | String | Obligatorio, 1–100 chars |
| `apellido` | String | Obligatorio, 1–100 chars |
| `especialidad` | Especialidad | Obligatorio, valor del enum |
| `activo` | boolean | Default `true`; solo médicos activos aparecen en búsquedas |

**Enum Especialidad**:
`MEDICINA_GENERAL`, `PEDIATRIA`, `CARDIOLOGIA`, `DERMATOLOGIA`,
`GINECOLOGIA`, `OFTALMOLOGIA`, `TRAUMATOLOGIA`, `PSIQUIATRIA`

---

### Disponibilidad

Franja horaria de un médico, reservable por un único paciente.
**Aggregate Root** del proceso de reserva; soporta bloqueo optimista.

| Campo | Tipo | Restricciones |
|-------|------|---------------|
| `id` | UUID | PK, inmutable |
| `medicoId` | UUID | FK → Medico, obligatorio |
| `fecha` | LocalDate | Obligatorio, ≥ fecha actual |
| `horaInicio` | LocalTime | Obligatorio, formato HH:mm |
| `horaFin` | LocalTime | Obligatorio, > `horaInicio` |
| `disponible` | boolean | Default `true`; se pone `false` al confirmar cita |
| `version` | Long | Optimistic locking (`@Version`); autoincremental por JPA |

**Invariante**: Una `Disponibilidad` no puede solaparse con otra del mismo médico en la misma fecha.

---

### Cita

Reserva formal que vincula paciente + médico + franja horaria.

| Campo | Tipo | Restricciones |
|-------|------|---------------|
| `id` | UUID | PK, inmutable |
| `pacienteId` | UUID | FK → Paciente, obligatorio |
| `medicoId` | UUID | FK → Medico, obligatorio |
| `disponibilidadId` | UUID | FK → Disponibilidad, obligatorio, único (1-to-1) |
| `fecha` | LocalDate | Denormalizado de Disponibilidad para consultas rápidas |
| `horaInicio` | LocalTime | Denormalizado de Disponibilidad |
| `horaFin` | LocalTime | Denormalizado de Disponibilidad |
| `estado` | EstadoCita | Default `CONFIRMADA` al crear |
| `fechaCreacion` | LocalDateTime | Inmutable, asignado por el sistema al crear |

**Enum EstadoCita**: `CONFIRMADA`, `CANCELADA`, `COMPLETADA`

---

### Notificacion (Value Object — no persistida en v1)

Representa el mensaje de confirmación enviado por WhatsApp.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `destinatario` | String | Número WhatsApp del paciente (E.164) |
| `mensajeTexto` | String | Texto con datos de la cita |
| `citaId` | UUID | Referencia a la cita confirmada |

---

## State Transitions — Cita

```
[CREACIÓN] ──► CONFIRMADA ──► CANCELADA  (terminal)
                    │
                    └────────► COMPLETADA (terminal)
```

- Solo se puede cancelar una cita `CONFIRMADA`.
- La transición a `COMPLETADA` la realiza el sistema al concluir la cita (fuera del alcance de US-01).

---

## Entity Relationships

```
Paciente 1 ──────────────────── N Cita
Medico   1 ──────────────────── N Cita
Medico   1 ──────────────────── N Disponibilidad
Disponibilidad 1 ─────────────── 1 Cita   (unique constraint)
```

---

## Layer Mapping

| Domain Entity | JPA Entity (`infrastructure`) | Spring Data Repo |
|---------------|------------------------------|------------------|
| `Paciente` | `PacienteJpaEntity` | `PacienteJpaRepository` |
| `Medico` | `MedicoJpaEntity` | `MedicoJpaRepository` |
| `Disponibilidad` | `DisponibilidadJpaEntity` | `DisponibilidadJpaRepository` |
| `Cita` | `CitaJpaEntity` | `CitaJpaRepository` |

**Rule**: Ninguna clase de dominio importa `jakarta.persistence.*`.
Los mappers entre domain entity ↔ JPA entity viven en `infrastructure/persistence/adapter/`.
