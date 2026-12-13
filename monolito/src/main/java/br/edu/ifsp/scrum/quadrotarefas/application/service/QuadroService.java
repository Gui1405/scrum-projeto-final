package br.edu.ifsp.scrum.quadrotarefas.application.service;

import br.edu.ifsp.scrum.quadrotarefas.application.port.in.ConsultarQuadroUseCase;
import br.edu.ifsp.scrum.quadrotarefas.application.port.in.InicializarQuadroSprintUseCase;
import br.edu.ifsp.scrum.quadrotarefas.application.port.out.QuadroRepositoryPort;
import br.edu.ifsp.scrum.quadrotarefas.application.port.out.TarefaRepositoryPort;
import br.edu.ifsp.scrum.quadrotarefas.domain.exception.RecursoNaoEncontradoException;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Quadro;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Tarefa;

import java.util.List;
import java.util.UUID;

public class QuadroService implements InicializarQuadroSprintUseCase, ConsultarQuadroUseCase {

    private final QuadroRepositoryPort quadroRepository;
    private final TarefaRepositoryPort tarefaRepository;

    public QuadroService(QuadroRepositoryPort quadroRepository, TarefaRepositoryPort tarefaRepository) {
        this.quadroRepository = quadroRepository;
        this.tarefaRepository = tarefaRepository;
    }

    @Override
    public Quadro executar(UUID sprintId, UUID projetoId, List<UUID> estoriasIds) {
        return quadroRepository.buscarPorSprintId(sprintId)
                .orElseGet(() -> {
                    Quadro novoQuadro = Quadro.criarPadraoParaSprint(sprintId, projetoId, estoriasIds);
                    return quadroRepository.salvar(novoQuadro);
                });
    }

    @Override
    public QuadroComTarefas executar(UUID sprintId) {
        Quadro quadro = quadroRepository.buscarPorSprintId(sprintId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Quadro não encontrado para a sprint: " + sprintId));
        List<Tarefa> tarefas = tarefaRepository.listarPorSprintId(sprintId);
        return new QuadroComTarefas(quadro, tarefas);
    }
}
