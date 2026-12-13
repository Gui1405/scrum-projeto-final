package br.edu.ifsp.scrum.quadrotarefas.api;

public class QuadroTarefasIndisponivelException extends RuntimeException {
    public QuadroTarefasIndisponivelException(String message, Throwable cause) {
        super(message, cause);
    }
}
