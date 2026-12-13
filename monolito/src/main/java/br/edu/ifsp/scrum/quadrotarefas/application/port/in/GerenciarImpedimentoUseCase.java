package br.edu.ifsp.scrum.quadrotarefas.application.port.in;

import br.edu.ifsp.scrum.quadrotarefas.domain.model.Tarefa;
import java.util.UUID;

public interface GerenciarImpedimentoUseCase {
    Tarefa bloquear(UUID tarefaId, String motivo);
    Tarefa desbloquear(UUID tarefaId, String resolvidoPor);
}
