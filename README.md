# Sistema de Controle de Processos Scrum (Tema 6): Monólito Modular

Projeto final de APIs e Microsserviços (GRUAPIM), IFSP Guarulhos, prof. Giovani Disperati.

Equipe: Arthur Ferreira Fernandes, Guilherme Barroso Costa, Isaque Gabriel da Silva Gonçalves e Yuri Forkel Vieira dos Santos.

Este é o estado do código **antes da extração** (tag `monolito-modular`). Um único projeto Spring Boot, organizado em um pacote de primeiro nível por Bounded Context:

```
br.edu.ifsp.scrum
├── identidade      dummy
├── backlog         dummy
├── planejamento    implementado (cria e inicia sprints)
├── quadrotarefas   implementado em Clean Architecture (alvo da extração)
│   ├── api                         QuadroTarefasGateway, a interface pública do módulo
│   ├── domain
│   ├── application
│   └── infrastructure
│       ├── in.web                  controllers do contrato /api/v1/quadro
│       ├── in.modulo               QuadroTarefasLocalAdapter (implementação local da interface)
│       ├── out.persistence         entidades JPA e adaptadores
│       └── config
├── cerimonias      dummy
├── progresso       dummy
├── colaboracao     dummy
├── notificacoes    dummy
└── integracoes     dummy
```

Regras de fronteira:

1. Um módulo só fala com outro pela interface pública dele. O `planejamento` usa apenas `quadrotarefas.api.QuadroTarefasGateway`.
2. Nenhum módulo acessa Service, Repository ou Entidade de outro.
3. Não há relacionamento JPA entre entidades de módulos diferentes: a sprint guarda o `quadroIdExterno` (UUID) e o quadro guarda o `sprintId` (UUID).

## Como subir

Requer JDK 21 ou mais novo e Maven 3.6.3 ou mais novo.

```bash
cd monolito
mvn spring-boot:run
```

O monólito sobe na porta 8080 com banco H2 em memória (`monolitodb`).

## Fluxo ponta a ponta

```bash
# 1. Criar a sprint (copie o "id")
curl -X POST http://localhost:8080/api/v1/sprints -H "Content-Type: application/json" \
  -d '{"projetoId":"a1b2c3d4-1111-2222-3333-444455556666","nome":"Sprint 01","meta":"Entregar o quadro","estoriasIds":["11111111-aaaa-bbbb-cccc-000000000001"]}'

# 2. Iniciar a sprint: o planejamento chama o quadrotarefas pela interface e o quadro é criado
curl -X POST http://localhost:8080/api/v1/sprints/<SPRINT_ID>/iniciar

# 3. Ver o quadro (copie o id das colunas)
curl http://localhost:8080/api/v1/quadro/sprints/<SPRINT_ID>

# 4. Criar uma tarefa (copie o "id")
curl -X POST http://localhost:8080/api/v1/quadro/tarefas -H "Content-Type: application/json" \
  -d '{"sprintId":"<SPRINT_ID>","estoriaId":"11111111-aaaa-bbbb-cccc-000000000001","titulo":"Implementar mover","horasRestantes":6}'

# 5. Bloquear e tentar mover: 422
curl -X PATCH http://localhost:8080/api/v1/quadro/tarefas/<TAREFA_ID>/bloquear -H "Content-Type: application/json" -d '{"motivo":"Aguardando contrato"}'
curl -X PATCH http://localhost:8080/api/v1/quadro/tarefas/<TAREFA_ID>/mover -H "Content-Type: application/json" -d '{"colunaDestinoId":"<COLUNA_EM_ANDAMENTO>"}'

# 6. Desbloquear e mover para Concluído: 200 e horasRestantes = 0
curl -X PATCH http://localhost:8080/api/v1/quadro/tarefas/<TAREFA_ID>/desbloquear -H "Content-Type: application/json" -d '{"resolvidoPor":"Scrum Master"}'
curl -X PATCH http://localhost:8080/api/v1/quadro/tarefas/<TAREFA_ID>/mover -H "Content-Type: application/json" -d '{"colunaDestinoId":"<COLUNA_CONCLUIDO>"}'
```

Uma 4ª tarefa movida para "Em revisão" (limite de WIP 3) recebe 409.
