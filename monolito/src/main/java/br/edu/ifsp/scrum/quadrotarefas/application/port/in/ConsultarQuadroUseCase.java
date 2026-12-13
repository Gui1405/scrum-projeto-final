package br.edu.ifsp.scrum.quadrotarefas.application.port.in;

import br.edu.ifsp.scrum.quadrotarefas.domain.model.Quadro;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Tarefa;
import java.util.List;
import java.util.UUID;

public interface ConsultarQuadroUseCase {
    QuadroComTarefas executar(UUID sprintId);

    record QuadroComTarefas(Quadro quadro, List<Tarefa> tarefas) {}
}
