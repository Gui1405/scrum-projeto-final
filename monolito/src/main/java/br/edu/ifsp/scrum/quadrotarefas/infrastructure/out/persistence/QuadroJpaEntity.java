package br.edu.ifsp.scrum.quadrotarefas.infrastructure.out.persistence;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "quadros")
public class QuadroJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID sprintId;

    @Column(nullable = false)
    private UUID projetoId;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "quadro_id")
    @OrderBy("ordem ASC")
    private List<ColunaJpaEntity> colunas = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "quadro_estorias", joinColumns = @JoinColumn(name = "quadro_id"))
    @Column(name = "estoria_id")
    private List<UUID> estoriasVinculadas = new ArrayList<>();

    public QuadroJpaEntity() {}

    public QuadroJpaEntity(UUID id, UUID sprintId, UUID projetoId, List<ColunaJpaEntity> colunas, List<UUID> estoriasVinculadas) {
        this.id = id;
        this.sprintId = sprintId;
        this.projetoId = projetoId;
        this.colunas = colunas;
        this.estoriasVinculadas = estoriasVinculadas;
    }

    public UUID getId() { return id; }
    public UUID getSprintId() { return sprintId; }
    public UUID getProjetoId() { return projetoId; }
    public List<ColunaJpaEntity> getColunas() { return colunas; }
    public List<UUID> getEstoriasVinculadas() { return estoriasVinculadas; }
}
