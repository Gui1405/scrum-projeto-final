package br.edu.ifsp.scrum.quadrotarefas.infrastructure.in.web;

import br.edu.ifsp.scrum.quadrotarefas.application.port.in.ConsultarQuadroUseCase;
import br.edu.ifsp.scrum.quadrotarefas.application.port.in.InicializarQuadroSprintUseCase;
import br.edu.ifsp.scrum.quadrotarefas.infrastructure.in.web.dto.QuadroDtos.InicializarQuadroRequest;
import br.edu.ifsp.scrum.quadrotarefas.infrastructure.in.web.dto.QuadroDtos.QuadroResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quadro/sprints")
public class QuadroController {

    private final InicializarQuadroSprintUseCase inicializarQuadroUseCase;
    private final ConsultarQuadroUseCase consultarQuadroUseCase;

    public QuadroController(InicializarQuadroSprintUseCase inicializarQuadroUseCase,
                            ConsultarQuadroUseCase consultarQuadroUseCase) {
        this.inicializarQuadroUseCase = inicializarQuadroUseCase;
        this.consultarQuadroUseCase = consultarQuadroUseCase;
    }

    @PostMapping
    public ResponseEntity<QuadroResponse> inicializar(@Valid @RequestBody InicializarQuadroRequest request) {
        var quadro = inicializarQuadroUseCase.executar(
                request.sprintId(),
                request.projetoId(),
                request.estoriasIds()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(QuadroResponse.from(quadro, List.of()));
    }

    @GetMapping("/{sprintId}")
    public ResponseEntity<QuadroResponse> consultar(@PathVariable UUID sprintId) {
        var resultado = consultarQuadroUseCase.executar(sprintId);
        return ResponseEntity.ok(QuadroResponse.from(resultado.quadro(), resultado.tarefas()));
    }
}
