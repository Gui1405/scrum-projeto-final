package br.edu.ifsp.scrum.quadrotarefas.domain.exception;

public class TarefaBloqueadaException extends RegraDeNegocioException {
    public TarefaBloqueadaException(String motivo) {
        super("Uma tarefa bloqueada não pode avançar de coluna. Impedimento ativo: " + motivo);
    }
}
