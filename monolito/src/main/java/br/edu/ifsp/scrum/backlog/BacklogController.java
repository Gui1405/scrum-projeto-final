package br.edu.ifsp.scrum.backlog;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/backlog/estorias")
public class BacklogController {

    @GetMapping
    public Map<String, Object> listarEstorias() {
        return Map.of(
                "modulo", "backlog (dummy)",
                "estorias", List.of(
                        Map.of("codigo", "HU-09", "titulo", "Quadro Kanban da sprint", "pontos", 8, "status", "PRONTA"),
                        Map.of("codigo", "HU-12", "titulo", "Dividir história em tarefas", "pontos", 3, "status", "PRONTA"),
                        Map.of("codigo", "HU-14", "titulo", "Sinalizar impedimentos", "pontos", 3, "status", "PRONTA")
                )
        );
    }
}
