package br.edu.ifsp.scrum.quadrotarefas.application.port.in;

import br.edu.ifsp.scrum.quadrotarefas.domain.model.Tarefa;
import java.util.UUID;

public interface CriarTarefaUseCase {
    Tarefa executar(CriarTarefaCommand command);

    record CriarTarefaCommand(
            UUID sprintId,
            UUID estoriaId,
            String titulo,
            String descricao,
            int horasRestantes,
            UUID responsavelId
    ) {}
}
