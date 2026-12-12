package br.edu.ifsp.scrum.planejamento.acl;

import br.edu.ifsp.scrum.planejamento.QuadroTarefasGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.UUID;

/**
 * Camada Anticorrupção (ACL) no Monólito.
 * Traduz o contrato HTTP externo do quadro-tarefas-service para o modelo interno
 * esperado pelo módulo de Planejamento, isolando falhas e mudanças de payload.
 */
@Component
public class QuadroTarefasHttpAdapter implements QuadroTarefasGateway {

    private final RestClient restClient;

    public QuadroTarefasHttpAdapter(
            RestClient.Builder builder,
            @Value("${integracao.quadro-tarefas.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public QuadroInicializadoResultado inicializarQuadroDaSprint(UUID sprintId, UUID projetoId, List<UUID> estoriasIds) {
        var requestBody = new InicializarQuadroExternalRequest(sprintId, projetoId, estoriasIds);

        try {
            var response = restClient.post()
                    .uri("/api/v1/quadro/sprints")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(InicializarQuadroExternalResponse.class);

            if (response == null) {
                throw new IntegracaoIndisponivelException("Resposta vazia do microsserviço quadro-tarefas-service.");
            }

            int totalColunas = response.colunas() != null ? response.colunas().size() : 0;
            return new QuadroInicializadoResultado(
                    response.quadroId(),
                    totalColunas,
                    response.totalEstoriasVinculadas()
            );
        } catch (RestClientException ex) {
            throw new IntegracaoIndisponivelException(
                    "Falha ao comunicar com quadro-tarefas-service via HTTP: " + ex.getMessage(), ex);
        }
    }

    record InicializarQuadroExternalRequest(UUID sprintId, UUID projetoId, List<UUID> estoriasIds) {}

    record ColunaExternalDto(UUID id, String nome, String categoria, Integer limiteWip) {}

    record InicializarQuadroExternalResponse(
            UUID quadroId,
            UUID sprintId,
            List<ColunaExternalDto> colunas,
            int totalEstoriasVinculadas
    ) {}
}
