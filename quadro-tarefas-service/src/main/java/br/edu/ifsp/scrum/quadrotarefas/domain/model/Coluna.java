package br.edu.ifsp.scrum.quadrotarefas.domain.model;

import java.util.UUID;

public class Coluna {
    private final UUID id;
    private final String nome;
    private final StatusCategoria categoria;
    private final Integer limiteWip;
    private final int ordem;

    public Coluna(UUID id, String nome, StatusCategoria categoria, Integer limiteWip, int ordem) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da coluna é obrigatório.");
        }
        if (limiteWip != null && limiteWip <= 0) {
            throw new IllegalArgumentException("Limite de WIP deve ser maior que zero.");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.nome = nome;
        this.categoria = categoria;
        this.limiteWip = limiteWip;
        this.ordem = ordem;
    }

    public boolean excedeWip(long quantidadeAtualNaColuna) {
        return limiteWip != null && quantidadeAtualNaColuna >= limiteWip;
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public StatusCategoria getCategoria() { return categoria; }
    public Integer getLimiteWip() { return limiteWip; }
    public int getOrdem() { return ordem; }
}
