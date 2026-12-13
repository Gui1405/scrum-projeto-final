package br.edu.ifsp.scrum.quadrotarefas.infrastructure.in.modulo;

import br.edu.ifsp.scrum.quadrotarefas.api.QuadroTarefasGateway;
import br.edu.ifsp.scrum.quadrotarefas.application.port.in.InicializarQuadroSprintUseCase;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Quadro;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class QuadroTarefasLocalAdapter implements QuadroTarefasGateway {

    private final InicializarQuadroSprintUseCase inicializarQuadroUseCase;

    public QuadroTarefasLocalAdapter(InicializarQuadroSprintUseCase inicializarQuadroUseCase) {
        this.inicializarQuadroUseCase = inicializarQuadroUseCase;
    }

    @Override
    public QuadroInicializadoResultado inicializarQuadroDaSprint(UUID sprintId, UUID projetoId, List<UUID> estoriasIds) {
        Quadro quadro = inicializarQuadroUseCase.executar(sprintId, projetoId, estoriasIds);
        return new QuadroInicializadoResultado(
                quadro.getId(),
                quadro.getColunas().size(),
                quadro.getEstoriasVinculadas().size()
        );
    }
}
