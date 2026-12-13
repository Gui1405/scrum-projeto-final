package br.edu.ifsp.scrum.planejamento;

import br.edu.ifsp.scrum.quadrotarefas.api.QuadroTarefasGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SprintService {

    private final SprintRepository sprintRepository;
    private final QuadroTarefasGateway quadroTarefasGateway;

    public SprintService(SprintRepository sprintRepository, QuadroTarefasGateway quadroTarefasGateway) {
        this.sprintRepository = sprintRepository;
        this.quadroTarefasGateway = quadroTarefasGateway;
    }

    @Transactional
    public SprintEntity criarSprint(UUID projetoId, String nome, String meta, List<UUID> estoriasIds) {
        SprintEntity sprint = new SprintEntity(projetoId, nome, meta, estoriasIds);
        return sprintRepository.save(sprint);
    }

    @Transactional
    public SprintEntity iniciarSprint(UUID sprintId) {
        SprintEntity sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new SprintNaoEncontradaException(sprintId));

        if (sprint.getStatus() != StatusSprint.PLANEJADA) {
            throw new IllegalStateException("Somente sprints com status PLANEJADA podem ser iniciadas.");
        }

        if (sprintRepository.existsByProjetoIdAndStatus(sprint.getProjetoId(), StatusSprint.ATIVA)) {
            throw new IllegalStateException("Já existe uma sprint ativa para este projeto (regra HU08).");
        }

        var resultadoQuadro = quadroTarefasGateway.inicializarQuadroDaSprint(
                sprint.getId(),
                sprint.getProjetoId(),
                sprint.getEstoriasIds()
        );

        sprint.iniciar(resultadoQuadro.quadroId());
        return sprintRepository.save(sprint);
    }

    @Transactional(readOnly = true)
    public List<SprintEntity> listarTodas() {
        return sprintRepository.findAll();
    }
}
