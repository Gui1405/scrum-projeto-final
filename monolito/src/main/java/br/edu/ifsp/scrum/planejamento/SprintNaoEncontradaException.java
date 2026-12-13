package br.edu.ifsp.scrum.planejamento;

import java.util.UUID;

public class SprintNaoEncontradaException extends RuntimeException {
    public SprintNaoEncontradaException(UUID sprintId) {
        super("Sprint não encontrada: " + sprintId);
    }
}
