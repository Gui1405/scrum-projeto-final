package br.edu.ifsp.scrum.quadrotarefas.api;

import java.util.List;
import java.util.UUID;

/**
 * Interface pública do módulo quadrotarefas. Os outros módulos só falam com ele por aqui.
 */
public interface QuadroTarefasGateway {

    QuadroInicializadoResultado inicializarQuadroDaSprint(UUID sprintId, UUID projetoId, List<UUID> estoriasIds);

    record QuadroInicializadoResultado(UUID quadroId, int totalColunas, int totalEstoriasVinculadas) {}
}
