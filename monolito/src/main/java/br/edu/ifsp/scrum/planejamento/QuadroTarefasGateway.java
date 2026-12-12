package br.edu.ifsp.scrum.planejamento;

import java.util.List;
import java.util.UUID;

/**
 * Interface de fronteira (Porta de Saída) usada pelo módulo de Planejamento
 * para se comunicar com o contexto de Execução da Sprint (Quadro e Tarefas).
 * Antes da extração (tag monolito-modular), era implementada por um adaptador local.
 * Após a extração (Fase 5), é implementada por um cliente HTTP com ACL.
 */
public interface QuadroTarefasGateway {
    QuadroInicializadoResultado inicializarQuadroDaSprint(UUID sprintId, UUID projetoId, List<UUID> estoriasIds);

    record QuadroInicializadoResultado(UUID quadroId, int totalColunas, int totalEstoriasVinculadas) {}
}
