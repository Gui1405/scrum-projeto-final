package br.edu.ifsp.scrum.quadrotarefas.application.port.out;

import br.edu.ifsp.scrum.quadrotarefas.domain.model.Tarefa;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TarefaRepositoryPort {
    Tarefa salvar(Tarefa tarefa);
    Optional<Tarefa> buscarPorId(UUID id);
    List<Tarefa> listarPorSprintId(UUID sprintId);
    long contarPorColunaId(UUID colunaId);
}
