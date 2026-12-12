package br.edu.ifsp.scrum.quadrotarefas.infrastructure.out.persistence;

import br.edu.ifsp.scrum.quadrotarefas.application.port.out.QuadroRepositoryPort;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Coluna;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Quadro;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class QuadroPersistenceAdapter implements QuadroRepositoryPort {

    private final SpringDataQuadroRepository repository;

    public QuadroPersistenceAdapter(SpringDataQuadroRepository repository) {
        this.repository = repository;
    }

    @Override
    public Quadro salvar(Quadro quadro) {
        var colunasJpa = quadro.getColunas().stream()
                .map(c -> new ColunaJpaEntity(c.getId(), c.getNome(), c.getCategoria(), c.getLimiteWip(), c.getOrdem()))
                .toList();
        var entity = new QuadroJpaEntity(
                quadro.getId(), quadro.getSprintId(), quadro.getProjetoId(),
                colunasJpa, quadro.getEstoriasVinculadas()
        );
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Quadro> buscarPorSprintId(UUID sprintId) {
        return repository.findBySprintId(sprintId).map(this::toDomain);
    }

    private Quadro toDomain(QuadroJpaEntity e) {
        var colunas = e.getColunas().stream()
                .map(c -> new Coluna(c.getId(), c.getNome(), c.getCategoria(), c.getLimiteWip(), c.getOrdem()))
                .toList();
        return new Quadro(e.getId(), e.getSprintId(), e.getProjetoId(), colunas, e.getEstoriasVinculadas());
    }
}
