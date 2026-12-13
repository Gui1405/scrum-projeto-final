package br.edu.ifsp.scrum.quadrotarefas.application.port.in;

import br.edu.ifsp.scrum.quadrotarefas.domain.model.Tarefa;
import java.util.UUID;

public interface MoverTarefaUseCase {
    Tarefa executar(UUID tarefaId, UUID colunaDestinoId);
}
