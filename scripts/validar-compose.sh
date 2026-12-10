#!/usr/bin/env bash
set -Eeuo pipefail
trap 'echo "Falha na linha $LINENO: $BASH_COMMAND" >&2' ERR
base=http://127.0.0.1:5173
api="$base/api/v1"
aguardar() {
  for tentativa in $(seq 1 90); do
    if curl -fsS --max-time 5 "$api/integrantes" | jq -e 'type == "array"' >/dev/null; then
      return 0
    fi
    sleep 2
  done
  echo 'API indisponível pelo proxy do frontend' >&2
  return 1
}
post() {
  echo "Cadastro: $1" >&2
  curl --fail-with-body -sS --max-time 20 -H 'Content-Type: application/json' -d "$2" "$api/$1"
}
aguardar
curl -fsS "$base/consultas" | grep 'id="app"' >/dev/null
ana=$(post integrantes '{"nome":"Ana CI","funcao":"Atacante"}' | jq -er .id)
bruno=$(post integrantes '{"nome":"Bruno CI","funcao":"Goleiro"}' | jq -er .id)
post times "$(jq -nc --argjson a "$ana" --argjson b "$bruno" '{clube:"Jazz CI",data:"2027-01-01",idsIntegrantes:[$a,$b]}')" | jq -e '.integrantes | length == 2'
post times "$(jq -nc --argjson a "$ana" '{clube:"Jazz CI",data:"2027-01-08",idsIntegrantes:[$a]}')" | jq -e '.integrantes | length == 1'
consultar() { echo "Consulta: $1" >&2; curl -fsS --max-time 20 "$api/consultas/$1"; }
consultar 'time-da-data?data=2027-01-01' | jq -e '.clube == "Jazz CI" and (.integrantes | length == 2)'
consultar integrante-mais-usado | jq -e --argjson id "$ana" '.id == $id'
consultar integrantes-do-time-mais-recorrente | jq -e '. == ["Ana CI"]'
consultar funcao-mais-recorrente | jq -e '.["Função"] == "Atacante"'
consultar clube-mais-recorrente | jq -e '.clube == "Jazz CI"'
consultar contagem-de-clubes | jq -e '. == {"Jazz CI":2}'
consultar contagem-por-funcao | jq -e '. == {"Atacante":2,"Goleiro":1}'
echo "Recriando containers e preservando volume"
docker compose down
docker compose up -d
aguardar
curl -fsS "$api/integrantes" | jq -e 'length == 2'
curl -fsS "$api/times" | jq -e 'length == 2'
consultar contagem-de-clubes | jq -e '. == {"Jazz CI":2}'
