package br.edu.ifsp.scrum.quadrotarefas.infrastructure.in.web.dto;

import br.edu.ifsp.scrum.quadrotarefas.domain.model.Coluna;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Quadro;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.StatusCategoria;
import br.edu.ifsp.scrum.quadrotarefas.domain.model.Tarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class QuadroDtos {

    public record InicializarQuadroRequest(
            @NotNull UUID sprintId,
            @NotNull UUID projetoId,
            List<UUID> estoriasIds
    ) {}

    public record ColunaResponse(UUID id, String nome, StatusCategoria categoria, Integer limiteWip, int ordem) {
        public static ColunaResponse from(Coluna c) {
            return new ColunaResponse(c.getId(), c.getNome(), c.getCategoria(), c.getLimiteWip(), c.getOrdem());
        }
    }

    public record QuadroResponse(
            UUID quadroId,
            UUID sprintId,
            UUID projetoId,
            List<ColunaResponse> colunas,
            int totalEstoriasVinculadas,
            List<TarefaResponse> tarefas
    ) {
        public static QuadroResponse from(Quadro q, List<Tarefa> tarefas) {
            return new QuadroResponse(
                    q.getId(),
                    q.getSprintId(),
                    q.getProjetoId(),
                    q.getColunas().stream().map(ColunaResponse::from).toList(),
                    q.getEstoriasVinculadas().size(),
                    tarefas.stream().map(TarefaResponse::from).toList()
            );
        }
    }

    public record CriarTarefaRequest(
            @NotNull UUID sprintId,
            @NotNull UUID estoriaId,
            @NotBlank String titulo,
            String descricao,
            int horasRestantes,
            UUID responsavelId
    ) {}

    public record MoverTarefaRequest(@NotNull UUID colunaDestinoId) {}

    public record BloquearTarefaRequest(@NotBlank String motivo) {}

    public record DesbloquearTarefaRequest(@NotBlank String resolvidoPor) {}

    public record TarefaResponse(
            UUID id,
            UUID sprintId,
            UUID estoriaId,
            String titulo,
            String descricao,
            UUID colunaId,
            UUID responsavelId,
            int horasRestantes,
            boolean bloqueada,
            String motivoImpedimento,
            String impedimentoResolvidoPor,
            Long duracaoUltimoBloqueioMinutos,
            LocalDateTime atualizadaEm
    ) {
        public static TarefaResponse from(Tarefa t) {
            return new TarefaResponse(
                    t.getId(), t.getSprintId(), t.getEstoriaId(), t.getTitulo(), t.getDescricao(),
                    t.getColunaId(), t.getResponsavelId(), t.getHorasRestantes(),
                    t.isBloqueada(), t.getMotivoImpedimento(), t.getImpedimentoResolvidoPor(),
                    t.getDuracaoUltimoBloqueioMinutos(), t.getAtualizadaEm()
            );
        }
    }
}
