# Integração contínua

Os workflows `.github/workflows/backend-ci.yml`, `.github/workflows/frontend-ci.yml` e `.github/workflows/compose-ci.yml` executam em pushes para main, pull requests e acionamento manual. São independentes do workflow de publicação criado pelo Blitz.

- Backend: Java 21, Maven Wrapper, testes e empacotamento.
- Frontend: Node 22, instalação pelo lockfile, lint, formatação, testes e build.
- Compose: constrói os containers, utiliza PostgreSQL local descartável, verifica a rota SPA e o proxy REST, cadastra dados fictícios, valida as sete consultas e recria os containers preservando o volume para verificar persistência.

Nenhuma credencial do Neon é necessária. O ambiente descartável do runner é removido ao final, inclusive em caso de falha. O script `scripts/validar-compose.sh` pressupõe um banco vazio e não deve ser executado sobre dados reais.

A primeira execução aprovou backend e frontend, mas falhou na integração Compose. O cenário usa duas composições distintas do mesmo clube, com empate de frequência: a lista de IDs mais curta vence quando é prefixo da outra, portanto o resultado esperado é Ana CI. O script informa a operação e a linha de falha para facilitar o diagnóstico. A execução do commit `1ddac10` aprovou os três jobs. Os workflows separados executam independentemente, em paralelo, preservando as verificações anteriores.

Os três workflows independentes foram aprovados no commit `8bcecb3`: backend, frontend e Compose.
