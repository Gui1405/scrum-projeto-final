package br.edu.ifsp.scrum.identidade;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/equipes/{projetoId}/membros")
public class IdentidadeController {

    @GetMapping
    public Map<String, Object> listarMembros(@PathVariable String projetoId) {
        return Map.of(
                "modulo", "identidade (dummy)",
                "projetoId", projetoId,
                "membros", List.of(
                        Map.of("nome", "Arthur Fernandes", "papel", "PRODUCT_OWNER"),
                        Map.of("nome", "Guilherme Costa", "papel", "SCRUM_MASTER"),
                        Map.of("nome", "Isaque Gonçalves", "papel", "DESENVOLVEDOR"),
                        Map.of("nome", "Yuri Santos", "papel", "DESENVOLVEDOR")
                )
        );
    }
}
