package br.edu.ifsp.scrum.planejamento.acl;

public class IntegracaoIndisponivelException extends RuntimeException {
    public IntegracaoIndisponivelException(String message) {
        super(message);
    }

    public IntegracaoIndisponivelException(String message, Throwable cause) {
        super(message, cause);
    }
}
