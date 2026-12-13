package br.edu.ifsp.scrum.planejamento;

import br.edu.ifsp.scrum.quadrotarefas.api.QuadroTarefasIndisponivelException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sprints")
public class SprintController {

    private final SprintService sprintService;

    public SprintController(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @PostMapping
    public ResponseEntity<SprintResponse> criar(@Valid @RequestBody CriarSprintRequest request) {
        SprintEntity sprint = sprintService.criarSprint(
                request.projetoId(),
                request.nome(),
                request.meta(),
                request.estoriasIds()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(SprintResponse.from(sprint));
    }

    @PostMapping("/{id}/iniciar")
    public ResponseEntity<SprintResponse> iniciar(@PathVariable UUID id) {
        SprintEntity sprint = sprintService.iniciarSprint(id);
        return ResponseEntity.ok(SprintResponse.from(sprint));
    }

    @GetMapping
    public ResponseEntity<List<SprintResponse>> listar() {
        return ResponseEntity.ok(sprintService.listarTodas().stream().map(SprintResponse::from).toList());
    }

    @ExceptionHandler(QuadroTarefasIndisponivelException.class)
    public ResponseEntity<Map<String, Object>> handleQuadroIndisponivel(QuadroTarefasIndisponivelException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "erro", "Microsserviço quadro-tarefas-service indisponível",
                "detalhe", ex.getMessage(),
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    @ExceptionHandler(SprintNaoEncontradaException.class)
    public ResponseEntity<Map<String, Object>> handleNaoEncontrada(SprintNaoEncontradaException ex) {
        return erro(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleRegraErro(IllegalStateException ex) {
        return erro(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of(
                "erro", mensagem,
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    public record CriarSprintRequest(
            @NotNull UUID projetoId,
            @NotBlank String nome,
            @NotBlank String meta,
            List<UUID> estoriasIds
    ) {}

    public record SprintResponse(
            UUID id,
            UUID projetoId,
            String nome,
            String meta,
            StatusSprint status,
            List<UUID> estoriasIds,
            UUID quadroIdExterno,
            LocalDateTime iniciadaEm
    ) {
        static SprintResponse from(SprintEntity e) {
            return new SprintResponse(
                    e.getId(), e.getProjetoId(), e.getNome(), e.getMeta(),
                    e.getStatus(), e.getEstoriasIds(), e.getQuadroIdExterno(), e.getIniciadaEm()
            );
        }
    }
}
