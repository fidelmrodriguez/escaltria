# Integração contínua

O workflow `.github/workflows/ci.yml` executa em pushes para main, pull requests e acionamento manual. É independente do workflow de publicação criado pelo Blitz.

- Backend: Java 21, Maven Wrapper, testes e empacotamento.
- Frontend: Node 22, instalação pelo lockfile, lint, formatação, testes e build.
- Compose: constrói os containers, utiliza PostgreSQL local descartável, verifica a rota SPA e o proxy REST, cadastra dados fictícios, valida as sete consultas e recria os containers preservando o volume para verificar persistência.

Nenhuma credencial do Neon é necessária. O ambiente descartável do runner é removido ao final, inclusive em caso de falha. O script `scripts/validar-compose.sh` pressupõe um banco vazio e não deve ser executado sobre dados reais.

A primeira execução deve ser acompanhada na aba Actions do GitHub. A configuração não equivale a uma execução aprovada; o resultado será confirmado após o push.
