#!/usr/bin/env bash
#
# Prova as restricoes 2.3.2 e 2.4.1 do cenario (RNF10 e RNF11).
# Rode com o ambiente no ar. Grave a tela: e a evidencia da apresentacao.
#
set -uo pipefail

FRONT_PORT="${FRONT_PORT:-80}"
BACK_PORT=8080
DB_PORT=5432
falhas=0

verde()    { printf '\033[32m%s\033[0m\n' "$1"; }
vermelho() { printf '\033[31m%s\033[0m\n' "$1"; }
ok()       { printf '  \033[32m[OK]\033[0m    %s\n' "$1"; }
erro()     { printf '  \033[31m[FALHA]\033[0m %s\n' "$1"; falhas=$((falhas + 1)); }

echo
echo "SCMAF — verificacao das restricoes de acesso"
echo "============================================"
echo

echo "1. O front-end responde na porta ${FRONT_PORT}"
if curl -fsS -o /dev/null -m 5 "http://localhost:${FRONT_PORT}/" 2>/dev/null; then
  ok "front acessivel em http://localhost:${FRONT_PORT}/"
else
  erro "front nao respondeu — o ambiente esta no ar?"
fi
echo

echo "2. O /api e encaminhado ao back-end pelo proxy reverso"
codigo="$(curl -s -o /dev/null -w '%{http_code}' -m 5 "http://localhost:${FRONT_PORT}/api/" 2>/dev/null)" || true
codigo="${codigo:-000}"
if [ "$codigo" = "000" ]; then
  erro "proxy nao encaminhou /api ao back-end"
elif [ "$codigo" -ge 500 ] 2>/dev/null; then
  erro "proxy encaminhou, mas o back-end respondeu HTTP ${codigo}"
else
  ok "proxy encaminhou (HTTP ${codigo})"
fi
echo

echo "3. O back-end NAO responde direto na porta ${BACK_PORT}  (RNF10)"
if curl -fsS -o /dev/null -m 3 "http://localhost:${BACK_PORT}/" 2>/dev/null; then
  erro "o back respondeu direto — a restricao 2.3.2 NAO esta cumprida"
else
  ok "conexao recusada: o back so e alcancavel pelo proxy"
fi
echo

echo "4. O banco NAO aceita conexao na porta ${DB_PORT}  (RNF11)"
if (exec 3<>"/dev/tcp/localhost/${DB_PORT}") 2>/dev/null; then
  exec 3<&- 2>/dev/null || true
  erro "a porta do banco esta aberta — a restricao 2.4.1 NAO esta cumprida"
else
  ok "conexao recusada: o banco so e alcancavel pelo back"
fi
echo

echo "5. Nenhuma credencial versionada"
if git ls-files --error-unmatch .env >/dev/null 2>&1; then
  erro ".env esta versionado — remova com: git rm --cached .env"
else
  ok ".env fora do controle de versao"
fi
echo

echo "============================================"
if [ "$falhas" -eq 0 ]; then
  verde "Todas as verificacoes passaram."
  echo "Evidencia pronta para o card INFRA-1."
  exit 0
else
  vermelho "${falhas} verificacao(oes) falharam."
  exit 1
fi
