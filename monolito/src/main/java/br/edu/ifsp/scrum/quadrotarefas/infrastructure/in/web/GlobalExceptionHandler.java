package br.edu.ifsp.scrum.quadrotarefas.infrastructure.in.web;

import br.edu.ifsp.scrum.quadrotarefas.domain.exception.LimiteWipExcedidoException;
import br.edu.ifsp.scrum.quadrotarefas.domain.exception.RecursoNaoEncontradoException;
import br.edu.ifsp.scrum.quadrotarefas.domain.exception.RegraDeNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice(basePackages = "br.edu.ifsp.scrum.quadrotarefas")
public class GlobalExceptionHandler {

    @ExceptionHandler(LimiteWipExcedidoException.class)
    public ResponseEntity<Map<String, Object>> handleWip(LimiteWipExcedidoException ex) {
        return erro(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<Map<String, Object>> handleRegra(RegraDeNegocioException ex) {
        return erro(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(RecursoNaoEncontradoException ex) {
        return erro(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of(
                "erro", mensagem,
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
