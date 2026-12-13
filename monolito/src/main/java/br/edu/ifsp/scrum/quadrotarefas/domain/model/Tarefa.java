package br.edu.ifsp.scrum.quadrotarefas.domain.model;

import br.edu.ifsp.scrum.quadrotarefas.domain.exception.LimiteWipExcedidoException;
import br.edu.ifsp.scrum.quadrotarefas.domain.exception.RegraDeNegocioException;
import br.edu.ifsp.scrum.quadrotarefas.domain.exception.TarefaBloqueadaException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public class Tarefa {
    private final UUID id;
    private final UUID sprintId;
    private final UUID estoriaId;
    private final String titulo;
    private final String descricao;
    private UUID colunaId;
    private UUID responsavelId;
    private int horasRestantes;
    private boolean bloqueada;
    private String motivoImpedimento;
    private LocalDateTime bloqueadaEm;
    private String impedimentoResolvidoPor;
    private Long duracaoUltimoBloqueioMinutos;
    private LocalDateTime atualizadaEm;

    public Tarefa(UUID id, UUID sprintId, UUID estoriaId, String titulo, String descricao,
                  UUID colunaId, UUID responsavelId, int horasRestantes,
                  boolean bloqueada, String motivoImpedimento, LocalDateTime bloqueadaEm,
                  String impedimentoResolvidoPor, Long duracaoUltimoBloqueioMinutos,
                  LocalDateTime atualizadaEm) {
        if (titulo == null || titulo.isBlank()) {
            throw new RegraDeNegocioException("O título da tarefa é obrigatório.");
        }
        if (horasRestantes < 0) {
            throw new RegraDeNegocioException("Horas restantes não pode ser negativo.");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.sprintId = sprintId;
        this.estoriaId = estoriaId;
        this.titulo = titulo;
        this.descricao = descricao;
        this.colunaId = colunaId;
        this.responsavelId = responsavelId;
        this.horasRestantes = horasRestantes;
        this.bloqueada = bloqueada;
        this.motivoImpedimento = motivoImpedimento;
        this.bloqueadaEm = bloqueadaEm;
        this.impedimentoResolvidoPor = impedimentoResolvidoPor;
        this.duracaoUltimoBloqueioMinutos = duracaoUltimoBloqueioMinutos;
        this.atualizadaEm = atualizadaEm != null ? atualizadaEm : LocalDateTime.now();
    }

    public void moverPara(Coluna destino, long quantidadeAtualNaColunaDestino) {
        if (this.bloqueada) {
            throw new TarefaBloqueadaException(this.motivoImpedimento);
        }
        if (!destino.getId().equals(this.colunaId) && destino.excedeWip(quantidadeAtualNaColunaDestino)) {
            throw new LimiteWipExcedidoException(destino.getNome(), destino.getLimiteWip());
        }
        this.colunaId = destino.getId();
        if (destino.getCategoria() == StatusCategoria.CONCLUIDO) {
            this.horasRestantes = 0; // Regra HU13
        }
        this.atualizadaEm = LocalDateTime.now();
    }

    public void bloquear(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new RegraDeNegocioException("O motivo do impedimento é obrigatório (HU14).");
        }
        this.bloqueada = true;
        this.motivoImpedimento = motivo;
        this.bloqueadaEm = LocalDateTime.now();
        this.atualizadaEm = LocalDateTime.now();
    }

    public void desbloquear(String resolvidoPor) {
        if (!this.bloqueada) {
            throw new RegraDeNegocioException("A tarefa não está bloqueada.");
        }
        if (resolvidoPor == null || resolvidoPor.isBlank()) {
            throw new RegraDeNegocioException("Informe quem resolveu o impedimento (HU14).");
        }
        this.duracaoUltimoBloqueioMinutos = this.bloqueadaEm != null
                ? Duration.between(this.bloqueadaEm, LocalDateTime.now()).toMinutes()
                : 0L;
        this.impedimentoResolvidoPor = resolvidoPor;
        this.bloqueada = false;
        this.motivoImpedimento = null;
        this.bloqueadaEm = null;
        this.atualizadaEm = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public UUID getSprintId() { return sprintId; }
    public UUID getEstoriaId() { return estoriaId; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public UUID getColunaId() { return colunaId; }
    public UUID getResponsavelId() { return responsavelId; }
    public int getHorasRestantes() { return horasRestantes; }
    public boolean isBloqueada() { return bloqueada; }
    public String getMotivoImpedimento() { return motivoImpedimento; }
    public LocalDateTime getBloqueadaEm() { return bloqueadaEm; }
    public String getImpedimentoResolvidoPor() { return impedimentoResolvidoPor; }
    public Long getDuracaoUltimoBloqueioMinutos() { return duracaoUltimoBloqueioMinutos; }
    public LocalDateTime getAtualizadaEm() { return atualizadaEm; }
}
