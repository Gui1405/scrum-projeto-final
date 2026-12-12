# Sistema de Controle de Processos Scrum (Tema 6) — Projeto Final de APIs e Microsserviços

**Instituição:** Instituto Federal de Educação, Ciência e Tecnologia de São Paulo (IFSP) — Câmpus Guarulhos  
**Curso:** Bacharelado em Engenharia de Computação  
**Disciplina:** APIs e Microsserviços (GRUAPIM) — Prof. Giovani Disperati  
**Autores:** Arthur Ferreira Fernandes, Guilherme Barroso Costa, Isaque Gabriel da Silva Gonçalves, Yuri Forkel Vieira dos Santos

---

## Visão Geral da Arquitetura

Este repositório contém a implementação da arquitetura distribuída resultante da extração do Bounded Context **Execução da Sprint (Quadro e Tarefas)** a partir do Monólito Modular:

- `monolito/` — Aplicação Spring Boot (porta `8080`) contendo o módulo `planejamento` (implementado), os demais 7 módulos do domínio Scrum (endpoints *dummy*) e a **Camada Anticorrupção (ACL)** via `RestClient` para se comunicar com o microsserviço extraído.
- `quadro-tarefas-service/` — Microsserviço autônomo Spring Boot (porta `8081`) implementado em **Clean Architecture**, responsável pelas regras de negócio do quadro Kanban, colunas, limites de WIP, tarefas e impedimentos.
- `docs/` — Diagramas arquiteturais em PlantUML (Context Map, Clean Architecture e Arquitetura Final).

---

## Pré-requisitos

- **Java 21** (JDK 21)
- **Apache Maven 3.9+** (ou `./mvnw` se configurado)
- `curl`, Postman ou Insomnia para testes HTTP

---

## Como Subir os Dois Projetos

Abra **dois terminais** separados na raiz do repositório.

### Terminal 1 — Subir o Microsserviço (`quadro-tarefas-service`, porta 8081)
```bash
cd quadro-tarefas-service
mvn spring-boot:run
```

### Terminal 2 — Subir o Monólito (`monolito`, porta 8080)
```bash
cd monolito
mvn spring-boot:run
```

---

## Demonstração do Fluxo Ponta a Ponta (cURL)

### 1. Criar uma Sprint no Monólito (`planejamento`)
```bash
curl -X POST http://localhost:8080/api/v1/sprints \
  -H "Content-Type: application/json" \
  -d '{
    "projetoId": "a1b2c3d4-1111-2222-3333-444455556666",
    "nome": "Sprint 01 - MVP",
    "meta": "Entregar quadro Kanban e controle de impedimentos",
    "estoriasIds": [
      "11111111-aaaa-bbbb-cccc-000000000001",
      "11111111-aaaa-bbbb-cccc-000000000002"
    ]
  }'
```
> Copie o `id` retornado (ex.: `<SPRINT_ID>`).

### 2. Iniciar a Sprint no Monólito (Dispara chamada HTTP REST para o `quadro-tarefas-service`)
```bash
curl -X POST http://localhost:8080/api/v1/sprints/<SPRINT_ID>/iniciar
```
O monólito altera o status da sprint para `ATIVA` e chama `POST http://localhost:8081/api/v1/quadro/sprints` através da ACL (`QuadroTarefasHttpAdapter`), retornando os dados da sprint junto ao `quadroId` criado no microsserviço.

### 3. Consultar o Quadro Kanban diretamente no Microsserviço
```bash
curl http://localhost:8081/api/v1/quadro/sprints/<SPRINT_ID>
```
> Copie os IDs das colunas retornadas (ex.: `<COLUNA_A_FAZER>`, `<COLUNA_EM_ANDAMENTO>`).

### 4. Criar uma Tarefa no Microsserviço (HU12)
```bash
curl -X POST http://localhost:8081/api/v1/quadro/tarefas \
  -H "Content-Type: application/json" \
  -d '{
    "sprintId": "<SPRINT_ID>",
    "estoriaId": "11111111-aaaa-bbbb-cccc-000000000001",
    "titulo": "Implementar endpoint de movimentação",
    "descricao": "Validar limite de WIP e impedimentos",
    "horasRestantes": 6,
    "responsavelId": "22222222-aaaa-bbbb-cccc-000000000001"
  }'
```
> Copie o `id` da tarefa retornada (`<TAREFA_ID>`).

### 5. Bloquear a Tarefa por Impedimento e Tentar Movê-la (Invariante de Domínio — HU14)
```bash
curl -X PATCH http://localhost:8081/api/v1/quadro/tarefas/<TAREFA_ID>/bloquear \
  -H "Content-Type: application/json" \
  -d '{"motivo": "Aguardando definição do contrato de API externa"}'

# Deve retornar HTTP 422 Unprocessable Entity (tarefa bloqueada não pode avançar de coluna)
curl -X PATCH http://localhost:8081/api/v1/quadro/tarefas/<TAREFA_ID>/mover \
  -H "Content-Type: application/json" \
  -d '{"colunaDestinoId": "<COLUNA_EM_ANDAMENTO>"}'
```

### 6. Desbloquear e Mover a Tarefa com Sucesso (HU09 / HU14)
```bash
curl -X PATCH http://localhost:8081/api/v1/quadro/tarefas/<TAREFA_ID>/desbloquear \
  -H "Content-Type: application/json" \
  -d '{"resolvidoPor": "Scrum Master"}'

curl -X PATCH http://localhost:8081/api/v1/quadro/tarefas/<TAREFA_ID>/mover \
  -H "Content-Type: application/json" \
  -d '{"colunaDestinoId": "<COLUNA_EM_ANDAMENTO>"}'
```

### 7. Testar Endpoints Dummy dos Demais Módulos do Monólito
```bash
curl http://localhost:8080/api/v1/equipes/a1b2c3d4-1111-2222-3333-444455556666/membros
curl http://localhost:8080/api/v1/backlog/estorias
curl http://localhost:8080/api/v1/cerimonias/reviews
curl http://localhost:8080/api/v1/progresso/sprints/<SPRINT_ID>/burndown
curl http://localhost:8080/api/v1/chat/salas/geral/mensagens
curl http://localhost:8080/api/v1/notificacoes
```

---

## Experimento da Fase 6 (Acoplamento Síncrono)

Para reproduzir a análise crítica da Fase 6:
1. Interrompa o processo do `quadro-tarefas-service` (`Ctrl+C` no Terminal 1).
2. Crie uma nova sprint no monólito e tente iniciá-la (`POST /api/v1/sprints/<NOVO_ID>/iniciar`).
3. Observe que o monólito falha com `HTTP 503 Service Unavailable` (capturando `ResourceAccessException`) e a sprint não consegue inicializar o quadro, demonstrando a fragilidade do acoplamento síncrono direto.

---

## Controle de Versão (Branch e Tag)

Sugestão de comandos para publicar no GitHub seguindo os critérios da disciplina:
```bash
git init
git checkout -b projeto-final
# (Opcional: faça o primeiro commit com o monólito antes da extração e crie a tag)
git tag -a monolito-modular -m "Estado do Monólito Modular antes da extração (Fase 4)"
git add .
git commit -m "feat: extração do microsserviço quadro-tarefas-service e integração via RestClient (Fase 5)"
git remote add origin https://github.com/<seu-usuario>/<seu-repositorio>.git
git push -u origin projeto-final --tags
```
