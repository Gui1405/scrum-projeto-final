# Sistema de Controle de Processos Scrum (Tema 6): do Monólito Modular ao Microsserviço

Projeto final de APIs e Microsserviços (GRUAPIM), IFSP Guarulhos, prof. Giovani Disperati.

Equipe: Arthur Ferreira Fernandes, Guilherme Barroso Costa, Isaque Gabriel da Silva Gonçalves e Yuri Forkel Vieira dos Santos.

## Estrutura

| Pasta | O que é | Porta |
|---|---|---|
| `monolito/` | Monólito modular: `planejamento` implementado, 7 módulos dummy e a camada anticorrupção que chama o microsserviço | 8080 |
| `quadro-tarefas-service/` | Contexto Execução da Sprint (quadro Kanban, tarefas, WIP e impedimentos) em Clean Architecture | 8081 |

Cada aplicação tem o próprio banco H2 em memória: `monolitodb` (sprints) e `quadrodb` (quadros, colunas e tarefas).

## Branch e tag

- O código final está na branch `projeto-final`.
- A tag `monolito-modular` marca o monólito antes da extração, com o módulo `quadrotarefas` dentro dele e a interface `QuadroTarefasGateway` implementada localmente.

Para comparar o antes e o depois:

```bash
git diff --stat monolito-modular projeto-final
git diff monolito-modular projeto-final -- monolito/src/main/java/br/edu/ifsp/scrum/planejamento
```

O segundo comando mostra que o `SprintService` e a interface `QuadroTarefasGateway` não mudaram na extração. A única mudança no `planejamento` foi o tratamento do novo erro de rede (HTTP 503) no controller.

## Como subir os dois projetos

Requer JDK 21 ou mais novo e Maven 3.6.3 ou mais novo. Abra dois terminais na raiz do repositório.

Terminal 1, microsserviço:

```bash
cd quadro-tarefas-service
mvn spring-boot:run
```

Terminal 2, monólito:

```bash
cd monolito
mvn spring-boot:run
```

O endereço do microsserviço fica em `monolito/src/main/resources/application.properties` (`integracao.quadro-tarefas.url`), junto com os tempos limite da chamada HTTP (2 s para conectar e 5 s para ler).

## Fluxo ponta a ponta

```bash
# 1. Criar a sprint no monólito (copie o "id")
curl -X POST http://localhost:8080/api/v1/sprints -H "Content-Type: application/json" \
  -d '{"projetoId":"a1b2c3d4-1111-2222-3333-444455556666","nome":"Sprint 01","meta":"Entregar o quadro","estoriasIds":["11111111-aaaa-bbbb-cccc-000000000001"]}'

# 2. Iniciar a sprint: o monólito chama POST :8081/api/v1/quadro/sprints e devolve a sprint ATIVA com o quadroIdExterno
curl -X POST http://localhost:8080/api/v1/sprints/<SPRINT_ID>/iniciar

# 3. Ver no microsserviço o quadro criado (copie o id das colunas)
curl http://localhost:8081/api/v1/quadro/sprints/<SPRINT_ID>

# 4. Criar uma tarefa (copie o "id")
curl -X POST http://localhost:8081/api/v1/quadro/tarefas -H "Content-Type: application/json" \
  -d '{"sprintId":"<SPRINT_ID>","estoriaId":"11111111-aaaa-bbbb-cccc-000000000001","titulo":"Implementar mover","horasRestantes":6}'

# 5. Bloquear e tentar mover: 422
curl -X PATCH http://localhost:8081/api/v1/quadro/tarefas/<TAREFA_ID>/bloquear -H "Content-Type: application/json" -d '{"motivo":"Aguardando contrato"}'
curl -X PATCH http://localhost:8081/api/v1/quadro/tarefas/<TAREFA_ID>/mover -H "Content-Type: application/json" -d '{"colunaDestinoId":"<COLUNA_EM_ANDAMENTO>"}'

# 6. Desbloquear e mover para Concluído: 200 e horasRestantes = 0
curl -X PATCH http://localhost:8081/api/v1/quadro/tarefas/<TAREFA_ID>/desbloquear -H "Content-Type: application/json" -d '{"resolvidoPor":"Scrum Master"}'
curl -X PATCH http://localhost:8081/api/v1/quadro/tarefas/<TAREFA_ID>/mover -H "Content-Type: application/json" -d '{"colunaDestinoId":"<COLUNA_CONCLUIDO>"}'
```

Uma 4ª tarefa movida para "Em revisão" (limite de WIP 3) recebe 409.

## Experimento da Fase 6 (acoplamento síncrono)

1. Pare o `quadro-tarefas-service` (Ctrl+C no terminal 1).
2. Crie outra sprint e tente iniciá-la:

```bash
curl -X POST http://localhost:8080/api/v1/sprints -H "Content-Type: application/json" \
  -d '{"projetoId":"b2c3d4e5-2222-3333-4444-555566667777","nome":"Sprint 02","meta":"Testar a falha","estoriasIds":["11111111-aaaa-bbbb-cccc-000000000002"]}'

curl -i -X POST http://localhost:8080/api/v1/sprints/<SPRINT_ID>/iniciar

# A sprint continua PLANEJADA
curl http://localhost:8080/api/v1/sprints
```

3. O monólito responde `503 Service Unavailable` em cerca de 10 ms e a sprint continua `PLANEJADA`:

```json
{
  "erro": "Microsserviço quadro-tarefas-service indisponível",
  "detalhe": "Falha ao comunicar com quadro-tarefas-service: ConnectException",
  "timestamp": "..."
}
```

Com o serviço travado (porta aberta, sem resposta), o 503 chega depois do tempo limite de leitura, 5 s.
