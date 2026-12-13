package br.edu.ifsp.scrum.quadrotarefas.acl;

import br.edu.ifsp.scrum.quadrotarefas.api.QuadroTarefasGateway;
import br.edu.ifsp.scrum.quadrotarefas.api.QuadroTarefasIndisponivelException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.UUID;

/**
 * Camada anticorrupção: implementa a interface do módulo chamando o quadro-tarefas-service por HTTP
 * e traduz o JSON remoto para o modelo que o resto do monólito já conhecia.
 */
@Component
public class QuadroTarefasHttpAdapter implements QuadroTarefasGateway {

    private final RestClient restClient;

    public QuadroTarefasHttpAdapter(RestClient.Builder builder,
                                    @Value("${integracao.quadro-tarefas.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public QuadroInicializadoResultado inicializarQuadroDaSprint(UUID sprintId, UUID projetoId, List<UUID> estoriasIds) {
        try {
            QuadroRemoto resposta = restClient.post()
                    .uri("/api/v1/quadro/sprints")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new InicializarQuadroRemoto(sprintId, projetoId, estoriasIds))
                    .retrieve()
                    .body(QuadroRemoto.class);

            if (resposta == null) {
                throw new RestClientException("resposta vazia");
            }
            int totalColunas = resposta.colunas() != null ? resposta.colunas().size() : 0;
            return new QuadroInicializadoResultado(resposta.quadroId(), totalColunas, resposta.totalEstoriasVinculadas());
        } catch (RestClientException ex) {
            Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
            String motivo = causa.getMessage() != null
                    ? causa.getClass().getSimpleName() + " (" + causa.getMessage() + ")"
                    : causa.getClass().getSimpleName();
            throw new QuadroTarefasIndisponivelException(
                    "Falha ao comunicar com quadro-tarefas-service: " + motivo, ex);
        }
    }

    record InicializarQuadroRemoto(UUID sprintId, UUID projetoId, List<UUID> estoriasIds) {}

    record ColunaRemota(UUID id, String nome, String categoria, Integer limiteWip, int ordem) {}

    record QuadroRemoto(UUID quadroId, UUID sprintId, List<ColunaRemota> colunas, int totalEstoriasVinculadas) {}
}
