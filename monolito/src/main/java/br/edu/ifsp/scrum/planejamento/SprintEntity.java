package br.edu.ifsp.scrum.planejamento;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "sprints")
public class SprintEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID projetoId;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String meta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSprint status = StatusSprint.PLANEJADA;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "sprint_estorias", joinColumns = @JoinColumn(name = "sprint_id"))
    @Column(name = "estoria_id")
    private List<UUID> estoriasIds = new ArrayList<>();

    private UUID quadroIdExterno;

    private LocalDateTime iniciadaEm;

    public SprintEntity() {}

    public SprintEntity(UUID projetoId, String nome, String meta, List<UUID> estoriasIds) {
        this.projetoId = projetoId;
        this.nome = nome;
        this.meta = meta;
        this.estoriasIds = estoriasIds != null ? new ArrayList<>(estoriasIds) : new ArrayList<>();
        this.status = StatusSprint.PLANEJADA;
    }

    public UUID getId() { return id; }
    public UUID getProjetoId() { return projetoId; }
    public String getNome() { return nome; }
    public String getMeta() { return meta; }
    public StatusSprint getStatus() { return status; }
    public List<UUID> getEstoriasIds() { return estoriasIds; }
    public UUID getQuadroIdExterno() { return quadroIdExterno; }
    public LocalDateTime getIniciadaEm() { return iniciadaEm; }

    public void iniciar(UUID quadroIdExterno) {
        this.status = StatusSprint.ATIVA;
        this.quadroIdExterno = quadroIdExterno;
        this.iniciadaEm = LocalDateTime.now();
    }
}
