package br.edu.ifsp.scrum.quadrotarefas.application.port.out;

import br.edu.ifsp.scrum.quadrotarefas.domain.model.Quadro;
import java.util.Optional;
import java.util.UUID;

public interface QuadroRepositoryPort {
    Quadro salvar(Quadro quadro);
    Optional<Quadro> buscarPorSprintId(UUID sprintId);
}
