# Feature Specification: US-01 · Reserva de Cita en Línea 24/7

**Feature Branch**: `001-reserva-cita-online`

**Épica**: E-01 | **Story Points**: 8 pts

**Created**: 2026-07-05

**Status**: Draft

**Input**: US-01 — Como paciente, quiero reservar una cita en línea en cualquier momento del día,
para no tener que llamar durante mi horario de almuerzo ni acumular intentos fallidos.

---

## User Scenarios & Testing *(mandatory)*

<!--
  CONSTITUTION — Principle II (BDD Testing): Acceptance scenarios written here are the
  source of truth for Cucumber .feature files. Each Given/When/Then block below MUST map
  to an automated functional test before the feature branch can be merged.
-->

### User Story 1 — Reserva exitosa de cita en cualquier horario (Priority: P1)

Un paciente registrado accede al sistema de citas en un momento en que la línea telefónica
de atención está cerrada (p. ej., noche, fin de semana), elige el médico de su preferencia,
selecciona una fecha y franja horaria disponible, y confirma la reserva. El sistema registra
la cita y le envía al paciente una notificación de confirmación por WhatsApp.

**Why this priority**: Es el flujo principal de valor. Sin esta historia no existe el producto.
Permite al paciente resolver su necesidad en cualquier momento sin depender de atención humana.

**Independent Test**: Puede probarse de forma aislada ejecutando el flujo completo desde la
búsqueda de médico hasta la recepción del mensaje de confirmación, sin necesidad de ninguna
otra historia de usuario.

**Acceptance Scenarios**:

1. **Dado** que el paciente accede al sistema fuera del horario de atención telefónica,
   **Cuando** elige médico, fecha y hora disponibles y confirma la reserva,
   **Entonces** la cita queda registrada con estado "Confirmada" y el paciente recibe
   un mensaje de confirmación por WhatsApp con los datos de la cita (médico, fecha, hora).

2. **Dado** que el paciente accede al sistema a cualquier hora del día o de la noche,
   **Cuando** navega por el catálogo de médicos disponibles,
   **Entonces** visualiza únicamente los médicos con al menos una franja horaria libre
   en los próximos 30 días.

---

### User Story 2 — Manejo de franja horaria no disponible (Priority: P2)

Un paciente intenta reservar una franja horaria que ya fue tomada por otro paciente
(condición de carrera o selección de slot ocupado). El sistema le informa claramente
que esa franja no está disponible y le facilita la elección de otra.

**Why this priority**: Protege la integridad del calendario médico e impide el doble agendamiento.
Complementa la historia P1 sin ser bloqueante para el MVP.

**Independent Test**: Puede verificarse de forma aislada intentando confirmar una cita sobre
un slot previamente marcado como ocupado en el sistema de pruebas y validando el mensaje
de rechazo mostrado al paciente.

**Acceptance Scenarios**:

1. **Dado** que el paciente ha seleccionado una franja horaria que ya está ocupada,
   **Cuando** intenta confirmarla,
   **Entonces** el sistema muestra esa franja como "No disponible" y presenta al paciente
   un mensaje que lo invita a elegir otra franja horaria.

2. **Dado** que dos pacientes intentan reservar la misma franja simultáneamente,
   **Cuando** ambos envían la confirmación al mismo tiempo,
   **Entonces** solo uno logra la reserva exitosa; el otro recibe la notificación de
   no disponibilidad y se le ofrece la posibilidad de seleccionar otra franja.

---

### Edge Cases

- ¿Qué ocurre cuando el médico no tiene ninguna franja disponible en los próximos 30 días?
  → El sistema informa al paciente y sugiere ampliar el rango de búsqueda o elegir otro médico.
- ¿Qué ocurre si el número de WhatsApp del paciente es incorrecto o no existe?
  → La cita queda registrada; el sistema intenta el envío y registra el fallo de notificación
  para seguimiento posterior, sin cancelar la reserva.
- ¿Qué ocurre si la sesión del paciente expira durante el proceso de selección?
  → El sistema redirige al paciente al inicio de sesión, conservando (si es posible)
  la selección parcial de médico y fecha.

---

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE permitir al paciente autenticado buscar médicos filtrando por
  especialidad, nombre o disponibilidad de fecha.
- **FR-002**: El sistema DEBE mostrar el calendario de disponibilidad de un médico seleccionado,
  diferenciando claramente las franjas libres de las ocupadas.
- **FR-003**: El sistema DEBE permitir al paciente seleccionar una franja horaria libre
  y proceder a la confirmación de la cita.
- **FR-004**: El sistema DEBE registrar la cita con estado "Confirmada" una vez que el paciente
  confirme, bloqueando esa franja para otros pacientes de forma inmediata.
- **FR-005**: El sistema DEBE enviar al paciente una notificación por WhatsApp con los datos
  de la cita (nombre del médico, especialidad, fecha y hora) tras la confirmación exitosa.
- **FR-006**: El sistema DEBE impedir el doble agendamiento de una misma franja horaria,
  incluso ante solicitudes simultáneas de múltiples pacientes.
- **FR-007**: El sistema DEBE mostrar claramente las franjas ocupadas como "No disponible"
  e invitar al paciente a seleccionar otra franja cuando intente confirmar una ya tomada.
- **FR-008**: El sistema DEBE estar disponible para recibir y procesar reservas las 24 horas
  del día, los 7 días de la semana, sin ventanas de mantenimiento durante horario de uso habitual.

### Key Entities

- **Paciente**: Persona registrada en el sistema; posee datos de contacto (número de WhatsApp),
  historial de citas e identidad verificada.
- **Médico**: Profesional de salud con especialidad, perfil público y agenda de disponibilidad
  configurable.
- **Disponibilidad**: Conjunto de franjas horarias asociadas a un médico en un rango de fechas,
  con estado libre u ocupado.
- **Cita**: Reserva formal que vincula un paciente con un médico en una franja horaria específica;
  posee estado (Confirmada, Cancelada, Completada).
- **Notificación**: Mensaje de confirmación enviado al paciente vía WhatsApp con los datos
  de la cita recién agendada.

---

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: El paciente puede completar el proceso de reserva (desde la búsqueda del médico
  hasta la confirmación) en menos de 5 minutos desde cualquier dispositivo.
- **SC-002**: El 100% de las citas confirmadas quedan registradas sin pérdida de datos
  y sin doble agendamiento en el mismo slot.
- **SC-003**: La notificación de confirmación por WhatsApp llega al paciente en un tiempo
  máximo de 2 minutos tras la confirmación de la reserva.
- **SC-004**: El sistema permanece disponible para reservas el 99,9% del tiempo
  (no más de ~8,7 h de inactividad al año).
- **SC-005**: Los pacientes que encuentran una franja no disponible logran completar
  la reserva en una franja alternativa en menos de 2 minutos adicionales.

---

## Assumptions

- El paciente ya cuenta con una cuenta registrada y verificada en el sistema antes de iniciar
  el proceso de reserva; el registro de nuevos pacientes está fuera del alcance de esta historia.
- Cada médico tiene su agenda de disponibilidad precargada en el sistema; la gestión de esa
  agenda es responsabilidad del médico o del administrador, no del flujo de esta historia.
- El número de WhatsApp del paciente está almacenado y verificado en su perfil; no se valida
  en tiempo real durante la reserva.
- Las reservas se limitan a citas individuales (un paciente, un médico, una franja); la gestión
  de citas grupales o de múltiples especialistas simultáneos queda fuera del alcance de v1.
- El rango de disponibilidad visible para el paciente es de 30 días calendario a partir
  de la fecha actual.
- La cancelación o reprogramación de citas ya confirmadas es un flujo independiente y está
  fuera del alcance de esta historia de usuario.
