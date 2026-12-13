package br.edu.ifsp.scrum.quadrotarefas.domain.exception;

public class LimiteWipExcedidoException extends RegraDeNegocioException {
    public LimiteWipExcedidoException(String nomeColuna, int limiteWip) {
        super("Limite de WIP (" + limiteWip + ") atingido na coluna '" + nomeColuna + "'.");
    }
}
