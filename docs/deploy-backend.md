# Publicação do backend

A API pode ser publicada a partir do Dockerfile existente em `backend/`, sem instalar Docker localmente. O provedor precisa oferecer execução de containers HTTP e acesso de saída ao PostgreSQL Neon.

## Configuração do serviço

- Repositório: `https://github.com/fidelmrodriguez/escaltria`.
- Branch: `main`.
- Contexto de build: `backend/`.
- Dockerfile: `Dockerfile` relativo ao contexto (ou `backend/Dockerfile` relativo à raiz).
- Porta HTTP: 8080 por padrão; a variável `PORT` permite usar a porta exigida pelo provedor.
- Comando de inicialização: o ENTRYPOINT do Dockerfile.

Configure no painel de segredos do provedor:

| Variável | Valor |
| --- | --- |
| DB_URL | `jdbc:postgresql://HOST_DIRETO/escaltria?sslmode=require` |
| DB_USER | Usuário do Neon |
| DB_PASSWORD | Senha do Neon |

Não inclua credenciais no Git, Dockerfile ou frontend. Use o mesmo banco já validado, sem recriar tabelas. O Flyway verifica as migrações na inicialização.

## Validação após deploy

Substitua `URL_DA_API` pelo endereço HTTPS atribuído pelo provedor:

- `https://URL_DA_API/api/v1/integrantes`: HTTP 200 e lista de integrantes.
- `https://URL_DA_API/api/v1/times`: HTTP 200 e lista de escalações.
- `https://URL_DA_API/openapi.json`: contrato OpenAPI.
- `https://URL_DA_API/api-docs/index.html`: Swagger UI.

Confira os logs de inicialização e a preservação dos registros já cadastrados. A API está publicada em `https://escaltria.fidelmrodriguez.prod.page`. A listagem de integrantes, escalações, contagem de clubes e o contrato OpenAPI foram verificados. O Blitz utiliza o Dockerfile do backend, com frontend desativado e banco Neon externo. No plano gratuito, o serviço entra em repouso após 30 minutos sem visitas; a inicialização observada levou cerca de 71 segundos. A disponibilidade e os limites do plano do provedor devem ser conferidos antes de publicar. A API de demonstração não possui autenticação; não use dados pessoais reais.
