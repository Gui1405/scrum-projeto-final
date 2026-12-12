package br.edu.ifsp.scrum.progresso;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/progresso/sprints/{sprintId}/burndown")
public class ProgressoController {

    @GetMapping
    public Map<String, Object> consultarBurndown(@PathVariable String sprintId) {
        return Map.of(
                "modulo", "progresso (dummy)",
                "sprintId", sprintId,
                "pontosPlanejados", 34,
                "pontosRestantes", 18,
                "desvioDetectado", false
        );
    }
}
