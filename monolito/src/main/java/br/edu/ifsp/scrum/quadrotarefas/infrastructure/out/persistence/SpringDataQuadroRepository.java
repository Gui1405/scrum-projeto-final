package br.edu.ifsp.scrum.quadrotarefas.infrastructure.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataQuadroRepository extends JpaRepository<QuadroJpaEntity, UUID> {
    Optional<QuadroJpaEntity> findBySprintId(UUID sprintId);
}
