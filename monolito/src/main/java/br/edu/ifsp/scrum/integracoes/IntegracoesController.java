package br.edu.ifsp.scrum.integracoes;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/integracoes/webhooks/github")
public class IntegracoesController {

    @PostMapping
    public Map<String, Object> receberWebhook(@RequestBody(required = false) Map<String, Object> payload) {
        return Map.of(
                "modulo", "integracoes (dummy)",
                "status", "EVENTO_RECEBIDO_E_TRADUZIDO",
                "origem", "GitHub"
        );
    }
}
