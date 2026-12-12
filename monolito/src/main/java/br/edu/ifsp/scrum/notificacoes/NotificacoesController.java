package br.edu.ifsp.scrum.notificacoes;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notificacoes")
public class NotificacoesController {

    @GetMapping
    public Map<String, Object> listarNotificacoes() {
        return Map.of(
                "modulo", "notificacoes (dummy)",
                "naoLidas", 1,
                "itens", List.of(
                        Map.of("tipo", "IMPEDIMENTO", "mensagem", "Tarefa bloqueada na Sprint 01", "lida", false)
                )
        );
    }
}
