package org.ups.citasalud.application.usecase;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.ups.citasalud.application.port.in.ListarMedicosUseCase;
import org.ups.citasalud.application.port.out.MedicoRepositoryPort;
import org.ups.citasalud.domain.model.Medico;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListarMedicosUseCaseImpl implements ListarMedicosUseCase {

    private final MedicoRepositoryPort medicoRepositoryPort;

    @Override
    public List<Medico> listar(String especialidad, String nombre) {
        return medicoRepositoryPort.findByEspecialidadAndNombre(especialidad, nombre);
    }
}
