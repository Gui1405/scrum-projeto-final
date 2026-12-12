package br.edu.ifsp.scrum.colaboracao;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat/salas/{salaId}/mensagens")
public class ColaboracaoController {

    @GetMapping
    public Map<String, Object> listarMensagens(@PathVariable String salaId) {
        return Map.of(
                "modulo", "colaboracao (dummy)",
                "salaId", salaId,
                "mensagens", List.of(
                        Map.of("autor", "Guilherme", "texto", "Daily começa em 5 minutos! @todos")
                )
        );
    }
}
