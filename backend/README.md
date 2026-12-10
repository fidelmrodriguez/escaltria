# Escaltria — Backend

API REST em Java 21 e Spring Boot 4.0.10, com Maven Wrapper 3.9.9, Spring Data JPA, Hibernate e Flyway.

[Visão geral](../README.md) · [API](../docs/api.md) · [Persistência](../docs/persistencia.md) · [Regras de negócio](../docs/regras-de-negocio.md)

[Instalação local completa](../docs/instalacao-local.md)

## Organização

Os pacotes originais `br.com.duxusdesafio` são preservados: `model` representa o domínio, `service` concentra os cadastros e análises, `persistence` implementa o acesso a dados e `web` expõe os contratos HTTP. As migrações ficam em `src/main/resources/db/migration`; os testes em `src/test`.

## Testes e build

Pré-requisito: JDK 21. Execute dentro de `backend/`:

```powershell
java -version
.\mvnw.cmd clean test
.\mvnw.cmd -DskipTests package
```

Em Linux/macOS, substitua `.\mvnw.cmd` por `bash mvnw`. Os testes usam HSQLDB em memória, migrações reais e contextos isolados. A execução local da etapa de exclusões aprovou 144 testes.

## Execução da API

Disponibilize um PostgreSQL com banco e usuário autorizados a criar o esquema. Configure as variáveis no PowerShell (substitua os valores de exemplo):

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/escaltria'
$env:DB_USER = 'escaltria'
$env:DB_PASSWORD = 'SUA_SENHA_LOCAL'
.\mvnw.cmd spring-boot:run
```

Não versione credenciais. O Flyway aplica as migrações e o Hibernate valida o esquema. A conexão com PostgreSQL 17.12 e a migração V1 foram validadas no Neon. A API aceita a variável opcional `PORT` (padrão 8080).

Para a demonstração em nuvem, siga o [guia PostgreSQL no Neon](../docs/neon.md).

Para publicar a API, consulte o [guia de hospedagem](../docs/deploy-backend.md).

## Contratos HTTP

- `/api/v1/integrantes`: cadastro e consultas de integrantes.
- `/api/v1/times`: cadastro e consultas de escalações.
- `/api/v1/consultas`: sete operações estatísticas.
- Swagger UI: `http://localhost:8080/api-docs/index.html`.
- OpenAPI: `http://localhost:8080/openapi.json`.

- `DELETE /api/v1/integrantes/{id}`: exclui integrante sem vínculo com escalações.
- `DELETE /api/v1/times/{id}`: exclui escalação e composição.
- `DELETE /api/v1/clubes?nome=...`: exclui as escalações do clube informado.
- `DELETE /api/v1/dados`: limpa todos os registros, sem remover tabelas.

Veja os exemplos, parâmetros e respostas em [docs/api.md](../docs/api.md).
