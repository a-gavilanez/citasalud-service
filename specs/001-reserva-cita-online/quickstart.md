# Quickstart: US-01 · Reserva de Cita en Línea 24/7

**Feature**: `specs/001-reserva-cita-online`
**Date**: 2026-07-05

Guía de validación end-to-end. Permite verificar que la feature funciona correctamente
sin entrar en detalles de implementación.

---

## Prerrequisitos

- Java 17 instalado y en el `PATH`
- Gradle 9.6.0 (`gradle wrapper` disponible en el proyecto)
- Variables de entorno configuradas:
  ```
  TWILIO_ACCOUNT_SID=<tu-account-sid>
  TWILIO_AUTH_TOKEN=<tu-auth-token>
  TWILIO_WHATSAPP_FROM=whatsapp:+14155238886
  ```
  > Para pruebas locales puede usarse un stub/mock del adaptador Twilio configurado
  > en `application-test.yml` con `notification.provider=mock`.

---

## 1. Compilar y ejecutar todos los tests

```bash
./gradlew clean test
```

Resultado esperado: todos los tests verdes, sin errores de compilación.

---

## 2. Verificar cobertura JaCoCo

```bash
./gradlew jacocoTestReport jacocoTestCoverageVerification
```

- Reporte HTML generado en `build/reports/jacoco/test/html/index.html`.
- La build falla si la cobertura global o por clase cae por debajo de 80%.

---

## 3. Ejecutar los tests Cucumber (funcionales)

```bash
./gradlew test --tests "*.CucumberRunnerIT"
```

Verifica los escenarios BDD:
- `features/reserva_exitosa.feature` → US-01 happy path
- `features/franja_no_disponible.feature` → US-01 sad path

---

## 4. Arrancar el servicio en local

```bash
./gradlew bootRun
```

El servicio quedará disponible en `http://localhost:8080`.

---

## 5. Validar la API manualmente

### Paso 1 — Listar médicos disponibles

```http
GET http://localhost:8080/api/v1/medicos
```

Respuesta esperada: array JSON con al menos un médico con `"activo": true`.

### Paso 2 — Consultar disponibilidad de un médico

```http
GET http://localhost:8080/api/v1/medicos/{medicoId}/disponibilidad?fechaDesde=2026-07-10&fechaHasta=2026-07-15
```

Respuesta esperada: objeto JSON con `"franjas"` conteniendo al menos una franja con `"disponible": true`.

### Paso 3 — Reservar una cita (happy path)

```http
POST http://localhost:8080/api/v1/citas
Content-Type: application/json

{
  "pacienteId": "<uuid-del-paciente>",
  "medicoId": "<uuid-del-medico>",
  "disponibilidadId": "<uuid-de-franja-disponible>"
}
```

Respuesta esperada:
- HTTP `201 Created`
- Body: objeto `CitaResponse` con `"estado": "CONFIRMADA"`
- El número WhatsApp del paciente recibe mensaje de confirmación (o en mock: log en consola)

### Paso 4 — Intentar reservar la misma franja (sad path)

Repetir el mismo `POST` del Paso 3 con el mismo `disponibilidadId`.

Respuesta esperada:
- HTTP `409 Conflict`
- Body: `ErrorResponse` con `"codigo": "FRANJA_NO_DISPONIBLE"`

---

## 6. Referencia de contratos y modelos

- Contrato OpenAPI completo: [`contracts/openapi.yml`](contracts/openapi.yml)
- Modelo de datos: [`data-model.md`](data-model.md)
- Investigación técnica: [`research.md`](research.md)
