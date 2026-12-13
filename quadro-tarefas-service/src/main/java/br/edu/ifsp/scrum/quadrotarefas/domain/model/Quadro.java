package br.edu.ifsp.scrum.quadrotarefas.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class Quadro {
    private final UUID id;
    private final UUID sprintId;
    private final UUID projetoId;
    private final List<Coluna> colunas;
    private final List<UUID> estoriasVinculadas;

    public Quadro(UUID id, UUID sprintId, UUID projetoId, List<Coluna> colunas, List<UUID> estoriasVinculadas) {
        this.id = id != null ? id : UUID.randomUUID();
        this.sprintId = sprintId;
        this.projetoId = projetoId;
        this.colunas = new ArrayList<>(colunas);
        this.estoriasVinculadas = estoriasVinculadas != null ? new ArrayList<>(estoriasVinculadas) : new ArrayList<>();
    }

    public static Quadro criarPadraoParaSprint(UUID sprintId, UUID projetoId, List<UUID> estoriasIds) {
        List<Coluna> colunasPadrao = List.of(
                new Coluna(UUID.randomUUID(), "A fazer", StatusCategoria.A_FAZER, null, 1),
                new Coluna(UUID.randomUUID(), "Em andamento", StatusCategoria.EM_ANDAMENTO, 5, 2),
                new Coluna(UUID.randomUUID(), "Em revisão", StatusCategoria.EM_ANDAMENTO, 3, 3),
                new Coluna(UUID.randomUUID(), "Concluído", StatusCategoria.CONCLUIDO, null, 4)
        );
        return new Quadro(UUID.randomUUID(), sprintId, projetoId, colunasPadrao, estoriasIds);
    }

    public Coluna obterColunaInicial() {
        return colunas.stream()
                .filter(c -> c.getCategoria() == StatusCategoria.A_FAZER)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Quadro não possui coluna inicial (A_FAZER)."));
    }

    public Optional<Coluna> buscarColuna(UUID colunaId) {
        return colunas.stream().filter(c -> c.getId().equals(colunaId)).findFirst();
    }

    public UUID getId() { return id; }
    public UUID getSprintId() { return sprintId; }
    public UUID getProjetoId() { return projetoId; }
    public List<Coluna> getColunas() { return Collections.unmodifiableList(colunas); }
    public List<UUID> getEstoriasVinculadas() { return Collections.unmodifiableList(estoriasVinculadas); }
}
