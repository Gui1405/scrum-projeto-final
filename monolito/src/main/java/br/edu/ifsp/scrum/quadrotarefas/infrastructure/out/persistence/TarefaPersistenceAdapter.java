package br.edu.ifsp.scrum.quadrotarefas.infrastructure.out.persistence;

import br.edu.ifsp.scrum.quadrotarefas.application.port.out.TarefaRepositoryPort;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Tarefa;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TarefaPersistenceAdapter implements TarefaRepositoryPort {

    private final SpringDataTarefaRepository repository;

    public TarefaPersistenceAdapter(SpringDataTarefaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Tarefa salvar(Tarefa t) {
        var entity = new TarefaJpaEntity(
                t.getId(), t.getSprintId(), t.getEstoriaId(), t.getTitulo(), t.getDescricao(),
                t.getColunaId(), t.getResponsavelId(), t.getHorasRestantes(),
                t.isBloqueada(), t.getMotivoImpedimento(), t.getBloqueadaEm(),
                t.getImpedimentoResolvidoPor(), t.getDuracaoUltimoBloqueioMinutos(),
                t.getAtualizadaEm()
        );
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Tarefa> buscarPorId(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Tarefa> listarPorSprintId(UUID sprintId) {
        return repository.findBySprintId(sprintId).stream().map(this::toDomain).toList();
    }

    @Override
    public long contarPorColunaId(UUID colunaId) {
        return repository.countByColunaId(colunaId);
    }

    private Tarefa toDomain(TarefaJpaEntity e) {
        return new Tarefa(
                e.getId(), e.getSprintId(), e.getEstoriaId(), e.getTitulo(), e.getDescricao(),
                e.getColunaId(), e.getResponsavelId(), e.getHorasRestantes(),
                e.isBloqueada(), e.getMotivoImpedimento(), e.getBloqueadaEm(),
                e.getImpedimentoResolvidoPor(), e.getDuracaoUltimoBloqueioMinutos(),
                e.getAtualizadaEm()
        );
    }
}
