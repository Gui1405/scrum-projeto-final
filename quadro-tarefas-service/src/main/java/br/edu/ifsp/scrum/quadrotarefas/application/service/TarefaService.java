package br.edu.ifsp.scrum.quadrotarefas.application.service;

import br.edu.ifsp.scrum.quadrotarefas.application.port.in.CriarTarefaUseCase;
import br.edu.ifsp.scrum.quadrotarefas.application.port.in.GerenciarImpedimentoUseCase;
import br.edu.ifsp.scrum.quadrotarefas.application.port.in.MoverTarefaUseCase;
import br.edu.ifsp.scrum.quadrotarefas.application.port.out.QuadroRepositoryPort;
import br.edu.ifsp.scrum.quadrotarefas.application.port.out.TarefaRepositoryPort;
import br.edu.ifsp.scrum.quadrotarefas.domain.exception.RecursoNaoEncontradoException;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Coluna;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Quadro;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Tarefa;

import java.time.LocalDateTime;
import java.util.UUID;

public class TarefaService implements CriarTarefaUseCase, MoverTarefaUseCase, GerenciarImpedimentoUseCase {

    private final TarefaRepositoryPort tarefaRepository;
    private final QuadroRepositoryPort quadroRepository;

    public TarefaService(TarefaRepositoryPort tarefaRepository, QuadroRepositoryPort quadroRepository) {
        this.tarefaRepository = tarefaRepository;
        this.quadroRepository = quadroRepository;
    }

    @Override
    public Tarefa executar(CriarTarefaCommand cmd) {
        Quadro quadro = quadroRepository.buscarPorSprintId(cmd.sprintId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Quadro não encontrado para a sprint: " + cmd.sprintId()));

        Coluna colunaInicial = quadro.obterColunaInicial();
        Tarefa tarefa = new Tarefa(
                UUID.randomUUID(),
                cmd.sprintId(),
                cmd.estoriaId(),
                cmd.titulo(),
                cmd.descricao(),
                colunaInicial.getId(),
                cmd.responsavelId(),
                cmd.horasRestantes(),
                false,
                null,
                null,
                null,
                null,
                LocalDateTime.now()
        );
        return tarefaRepository.salvar(tarefa);
    }

    @Override
    public Tarefa executar(UUID tarefaId, UUID colunaDestinoId) {
        Tarefa tarefa = buscarTarefa(tarefaId);
        Quadro quadro = quadroRepository.buscarPorSprintId(tarefa.getSprintId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Quadro não encontrado para a sprint."));

        Coluna destino = quadro.buscarColuna(colunaDestinoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Coluna destino não encontrada: " + colunaDestinoId));

        long quantidadeAtual = tarefaRepository.contarPorColunaId(colunaDestinoId);
        tarefa.moverPara(destino, quantidadeAtual);
        return tarefaRepository.salvar(tarefa);
    }

    @Override
    public Tarefa bloquear(UUID tarefaId, String motivo) {
        Tarefa tarefa = buscarTarefa(tarefaId);
        tarefa.bloquear(motivo);
        return tarefaRepository.salvar(tarefa);
    }

    @Override
    public Tarefa desbloquear(UUID tarefaId, String resolvidoPor) {
        Tarefa tarefa = buscarTarefa(tarefaId);
        tarefa.desbloquear(resolvidoPor);
        return tarefaRepository.salvar(tarefa);
    }

    private Tarefa buscarTarefa(UUID tarefaId) {
        return tarefaRepository.buscarPorId(tarefaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarefa não encontrada: " + tarefaId));
    }
}
