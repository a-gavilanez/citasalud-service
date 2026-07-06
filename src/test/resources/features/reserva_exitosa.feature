Feature: Reserva exitosa de cita médica en línea 24/7
  Como paciente, quiero reservar una cita en línea en cualquier momento del día,
  para no tener que llamar durante mi horario de almuerzo.

  Background:
    Given existe un médico activo con nombre "Carlos Ramírez" y especialidad "MEDICINA_GENERAL"
    And existe un paciente con teléfono "+573001234567"
    And el médico tiene una franja horaria disponible

  Scenario: Reserva exitosa de cita
    When el paciente reserva la cita en esa franja horaria
    Then la cita queda registrada con estado "CONFIRMADA"
    And se envía una notificación de confirmación al paciente

  Scenario: La franja queda marcada como no disponible tras la reserva
    When el paciente reserva la cita en esa franja horaria
    Then la franja ya no está disponible para otros pacientes
