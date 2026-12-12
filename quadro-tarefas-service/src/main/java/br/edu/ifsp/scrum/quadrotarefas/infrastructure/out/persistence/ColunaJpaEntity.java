package br.edu.ifsp.scrum.quadrotarefas.infrastructure.out.persistence;

import br.edu.ifsp.scrum.quadrotarefas.domain.model.StatusCategoria;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "colunas")
public class ColunaJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusCategoria categoria;

    private Integer limiteWip;

    private int ordem;

    public ColunaJpaEntity() {}

    public ColunaJpaEntity(UUID id, String nome, StatusCategoria categoria, Integer limiteWip, int ordem) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.limiteWip = limiteWip;
        this.ordem = ordem;
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public StatusCategoria getCategoria() { return categoria; }
    public Integer getLimiteWip() { return limiteWip; }
    public int getOrdem() { return ordem; }
}
