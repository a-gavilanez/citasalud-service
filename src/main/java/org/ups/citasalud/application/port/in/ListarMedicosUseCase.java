package org.ups.citasalud.application.port.in;

import org.ups.citasalud.domain.model.Medico;

import java.util.List;

public interface ListarMedicosUseCase {
    List<Medico> listar(String especialidad, String nombre);
}
