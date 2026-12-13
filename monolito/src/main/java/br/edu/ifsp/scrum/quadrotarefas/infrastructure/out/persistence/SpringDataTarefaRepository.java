package br.edu.ifsp.scrum.quadrotarefas.infrastructure.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SpringDataTarefaRepository extends JpaRepository<TarefaJpaEntity, UUID> {
    List<TarefaJpaEntity> findBySprintId(UUID sprintId);
    long countByColunaId(UUID colunaId);
}
