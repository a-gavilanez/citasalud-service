Feature: Manejo de franja horaria no disponible
  Como paciente, cuando intento reservar una franja ya ocupada,
  el sistema me informa y me invita a elegir otra.

  Background:
    Given existe un médico activo con nombre "Carlos Ramírez" y especialidad "MEDICINA_GENERAL"
    And existe un paciente con teléfono "+573001234567"
    And el médico tiene una franja horaria ya ocupada

  Scenario: Intento de reservar franja ya ocupada
    When el paciente intenta reservar esa franja ocupada
    Then el sistema responde con error de conflicto
    And el mensaje de error contiene el código "FRANJA_NO_DISPONIBLE"