package br.edu.ifsp.scrum.planejamento;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SprintRepository extends JpaRepository<SprintEntity, UUID> {
    boolean existsByProjetoIdAndStatus(UUID projetoId, StatusSprint status);
}
