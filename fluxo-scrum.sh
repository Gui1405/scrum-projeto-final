#!/usr/bin/env bash
chcp.com 65001 >/dev/null 2>&1
export PYTHONIOENCODING=utf-8

H='Content-Type: application/json'
MONO=http://localhost:8080
QUADRO=http://localhost:8081
ESTORIA=11111111-aaaa-bbbb-cccc-000000000001
ACERTOS=0
ERROS=0

passo() { printf '\n\033[1;36m%s\033[0m\n' "$1"; }

chamar() {
  local m=$1 u=$2 d=$3 r
  if [ -n "$d" ]; then
    echo "\$ curl -X $m $u -d '$d'"
    r=$(curl -s -w $'\n%{http_code}' -X "$m" "$u" -H "$H" -d "$d")
  else
    echo "\$ curl -X $m $u"
    r=$(curl -s -w $'\n%{http_code}' -X "$m" "$u")
  fi
  CODIGO=${r##*$'\n'}
  CORPO=${r%$'\n'*}
  if [ "$MOSTRAR" != "nao" ]; then
    echo "$CORPO" | python -c "import sys,json;print(json.dumps(json.load(sys.stdin),indent=2,ensure_ascii=False))" 2>/dev/null || echo "$CORPO"
  fi
}

espera() {
  if [ "$CODIGO" = "$1" ]; then
    printf '\033[1;32mHTTP %s (esperado %s) OK\033[0m\n' "$CODIGO" "$1"; ACERTOS=$((ACERTOS+1))
  else
    printf '\033[1;31mHTTP %s (esperado %s) FALHOU\033[0m\n' "$CODIGO" "$1"; ERROS=$((ERROS+1))
  fi
}

campo() { echo "$CORPO" | python -c "import sys,json;d=json.load(sys.stdin);print($1)"; }

if ! curl -s -o /dev/null "$MONO/api/v1/sprints" || ! curl -s -o /dev/null "$QUADRO/api/v1/quadro/sprints/$ESTORIA"; then
  echo "Os servicos nao estao no ar. Suba o quadro-tarefas-service (8081) e o monolito (8080) primeiro."
  exit 1
fi

PROJETO=$(python -c "import uuid;print(uuid.uuid4())")
echo "Projeto novo a cada execução, para poder repetir o fluxo: $PROJETO"

passo "1. Criar a sprint no monólito"
chamar POST "$MONO/api/v1/sprints" "{\"projetoId\":\"$PROJETO\",\"nome\":\"Sprint 01\",\"meta\":\"Entregar o quadro\",\"estoriasIds\":[\"$ESTORIA\"]}"
espera 201
SID=$(campo 'd["id"]')

passo "2. Iniciar a sprint: o monólito chama o quadro-tarefas-service pela ACL"
chamar POST "$MONO/api/v1/sprints/$SID/iniciar"
espera 200

passo "3. Ver no microsserviço o quadro criado"
chamar GET "$QUADRO/api/v1/quadro/sprints/$SID"
espera 200
ANDAMENTO=$(campo 'next(c["id"] for c in d["colunas"] if c["nome"]=="Em andamento")')
REVISAO=$(campo 'next(c["id"] for c in d["colunas"] if c["limiteWip"]==3)')
CONCLUIDO=$(campo 'next(c["id"] for c in d["colunas"] if c["categoria"]=="CONCLUIDO")')

passo "4. Criar uma tarefa"
chamar POST "$QUADRO/api/v1/quadro/tarefas" "{\"sprintId\":\"$SID\",\"estoriaId\":\"$ESTORIA\",\"titulo\":\"Implementar mover\",\"horasRestantes\":6}"
espera 201
TID=$(campo 'd["id"]')

passo "5. Bloquear a tarefa e tentar mover: tem que dar 422"
chamar PATCH "$QUADRO/api/v1/quadro/tarefas/$TID/bloquear" '{"motivo":"Aguardando contrato"}'
espera 200
chamar PATCH "$QUADRO/api/v1/quadro/tarefas/$TID/mover" "{\"colunaDestinoId\":\"$ANDAMENTO\"}"
espera 422

passo "6. Desbloquear e mover para Concluído: 200 e horasRestantes = 0"
chamar PATCH "$QUADRO/api/v1/quadro/tarefas/$TID/desbloquear" '{"resolvidoPor":"Scrum Master"}'
espera 200
chamar PATCH "$QUADRO/api/v1/quadro/tarefas/$TID/mover" "{\"colunaDestinoId\":\"$CONCLUIDO\"}"
espera 200
echo "horasRestantes = $(campo 'd["horasRestantes"]')"

passo "Extra. Limite de WIP: 4 tarefas para \"Em revisão\" (limite 3), a 4ª recebe 409"
for i in 1 2 3 4; do
  MOSTRAR=nao chamar POST "$QUADRO/api/v1/quadro/tarefas" "{\"sprintId\":\"$SID\",\"estoriaId\":\"$ESTORIA\",\"titulo\":\"Revisar parte $i\",\"horasRestantes\":2}"
  T=$(campo 'd["id"]')
  if [ "$i" = 4 ]; then MOSTRAR=sim; else MOSTRAR=nao; fi
  chamar PATCH "$QUADRO/api/v1/quadro/tarefas/$T/mover" "{\"colunaDestinoId\":\"$REVISAO\"}"
  if [ "$i" = 4 ]; then espera 409; else espera 200; fi
done
MOSTRAR=sim

printf '\n\033[1m%s acertos, %s falhas\033[0m\n' "$ACERTOS" "$ERROS"
echo "Para ver o 503 da Fase 6: feche o quadro-tarefas-service e tente iniciar outra sprint."
