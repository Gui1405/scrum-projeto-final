package br.edu.ifsp.scrum.quadrotarefas.application.port.in;

import br.edu.ifsp.scrum.quadrotarefas.domain.model.Quadro;
import java.util.List;
import java.util.UUID;

public interface InicializarQuadroSprintUseCase {
    Quadro executar(UUID sprintId, UUID projetoId, List<UUID> estoriasIds);
}
