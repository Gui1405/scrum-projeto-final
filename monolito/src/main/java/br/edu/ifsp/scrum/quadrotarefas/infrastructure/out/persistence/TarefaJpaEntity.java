package br.edu.ifsp.scrum.quadrotarefas.infrastructure.out.persistence;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tarefas")
public class TarefaJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID sprintId;

    @Column(nullable = false)
    private UUID estoriaId;

    @Column(nullable = false)
    private String titulo;

    private String descricao;

    @Column(nullable = false)
    private UUID colunaId;

    private UUID responsavelId;

    private int horasRestantes;

    private boolean bloqueada;

    private String motivoImpedimento;

    private LocalDateTime bloqueadaEm;

    private String impedimentoResolvidoPor;

    private Long duracaoUltimoBloqueioMinutos;

    private LocalDateTime atualizadaEm;

    public TarefaJpaEntity() {}

    public TarefaJpaEntity(UUID id, UUID sprintId, UUID estoriaId, String titulo, String descricao,
                           UUID colunaId, UUID responsavelId, int horasRestantes,
                           boolean bloqueada, String motivoImpedimento, LocalDateTime bloqueadaEm,
                           String impedimentoResolvidoPor, Long duracaoUltimoBloqueioMinutos,
                           LocalDateTime atualizadaEm) {
        this.id = id;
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
        this.atualizadaEm = atualizadaEm;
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
