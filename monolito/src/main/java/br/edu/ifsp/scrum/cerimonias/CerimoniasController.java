package br.edu.ifsp.scrum.cerimonias;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cerimonias/reviews")
public class CerimoniasController {

    @GetMapping
    public Map<String, Object> listarReviews() {
        return Map.of(
                "modulo", "cerimonias (dummy)",
                "reviews", List.of(
                        Map.of("sprint", "Sprint 01", "incrementoAceito", true, "acoesMelhoria", 2)
                )
        );
    }
}
