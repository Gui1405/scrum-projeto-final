package br.edu.ifsp.scrum.quadrotarefas.infrastructure.in.web;

import br.edu.ifsp.scrum.quadrotarefas.application.port.in.CriarTarefaUseCase;
import br.edu.ifsp.scrum.quadrotarefas.application.port.in.CriarTarefaUseCase.CriarTarefaCommand;
import br.edu.ifsp.scrum.quadrotarefas.application.port.in.GerenciarImpedimentoUseCase;
import br.edu.ifsp.scrum.quadrotarefas.application.port.in.MoverTarefaUseCase;
import br.edu.ifsp.scrum.quadrotarefas.infrastructure.in.web.dto.QuadroDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quadro/tarefas")
public class TarefaController {

    private final CriarTarefaUseCase criarTarefaUseCase;
    private final MoverTarefaUseCase moverTarefaUseCase;
    private final GerenciarImpedimentoUseCase gerenciarImpedimentoUseCase;

    public TarefaController(CriarTarefaUseCase criarTarefaUseCase,
                            MoverTarefaUseCase moverTarefaUseCase,
                            GerenciarImpedimentoUseCase gerenciarImpedimentoUseCase) {
        this.criarTarefaUseCase = criarTarefaUseCase;
        this.moverTarefaUseCase = moverTarefaUseCase;
        this.gerenciarImpedimentoUseCase = gerenciarImpedimentoUseCase;
    }

    @PostMapping
    public ResponseEntity<TarefaResponse> criar(@Valid @RequestBody CriarTarefaRequest req) {
        var tarefa = criarTarefaUseCase.executar(new CriarTarefaCommand(
                req.sprintId(), req.estoriaId(), req.titulo(), req.descricao(),
                req.horasRestantes(), req.responsavelId()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(TarefaResponse.from(tarefa));
    }

    @PatchMapping("/{id}/mover")
    public ResponseEntity<TarefaResponse> mover(@PathVariable UUID id, @Valid @RequestBody MoverTarefaRequest req) {
        var tarefa = moverTarefaUseCase.executar(id, req.colunaDestinoId());
        return ResponseEntity.ok(TarefaResponse.from(tarefa));
    }

    @PatchMapping("/{id}/bloquear")
    public ResponseEntity<TarefaResponse> bloquear(@PathVariable UUID id, @Valid @RequestBody BloquearTarefaRequest req) {
        var tarefa = gerenciarImpedimentoUseCase.bloquear(id, req.motivo());
        return ResponseEntity.ok(TarefaResponse.from(tarefa));
    }

    @PatchMapping("/{id}/desbloquear")
    public ResponseEntity<TarefaResponse> desbloquear(@PathVariable UUID id, @Valid @RequestBody DesbloquearTarefaRequest req) {
        var tarefa = gerenciarImpedimentoUseCase.desbloquear(id, req.resolvidoPor());
        return ResponseEntity.ok(TarefaResponse.from(tarefa));
    }
}
