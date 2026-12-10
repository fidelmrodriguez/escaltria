# Escaltria

[![Frontend Vue CI](https://img.shields.io/github/actions/workflow/status/fidelmrodriguez/escaltria/frontend-ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=Frontend%20Vue%20CI)](https://github.com/fidelmrodriguez/escaltria/actions/workflows/frontend-ci.yml) [![Backend Java CI](https://img.shields.io/github/actions/workflow/status/fidelmrodriguez/escaltria/backend-ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=Backend%20Java%20CI)](https://github.com/fidelmrodriguez/escaltria/actions/workflows/backend-ci.yml) [![Docker Compose CI](https://img.shields.io/github/actions/workflow/status/fidelmrodriguez/escaltria/compose-ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=Docker%20Compose%20CI)](https://github.com/fidelmrodriguez/escaltria/actions/workflows/compose-ci.yml)

**Escaltria** é uma aplicação de gestão de escalações de times esportivos e de eSports, desenvolvida como solução para um desafio técnico de Analista Desenvolvedor. Permite cadastrar integrantes, montar times e analisar o histórico de escalações.

[Acessar aplicação](https://escaltria.netlify.app/) · [Backend Java](backend/README.md) · [Frontend Vue](frontend/README.md) · [Arquitetura](docs/arquitetura.md) · [API](docs/api.md) · [Enunciado original](docs/desafio/README.md)

[Guia completo de instalação local](docs/instalacao-local.md) · [Roteiro de avaliação e resultados esperados](docs/avaliacao.md)

## Funcionalidades

| Área | Situação |
| --- | --- |
| Integrantes | Cadastro, listagem e exclusão na interface; consulta individual via API |
| Escalações | Cadastro transacional com quantidade variável de integrantes, listagem, consulta individual e exclusão de escalações |
| Limpeza geral | Exclusão confirmada dos registros, preservando tabelas e migrações |
| Análises | Sete consultas em Java, com filtros de data e período conforme a operação |
| Documentação HTTP | OpenAPI 3.0.3 e Swagger UI |
| Interface web | Cadastro e listagem de integrantes, montagem de escalações e sete consultas |

## Tecnologias

| Camada | Tecnologias |
| --- | --- |
| Backend | Java 21, Spring Boot 4.0.10, Maven Wrapper 3.9.9 |
| Persistência | Spring Data JPA, Hibernate, PostgreSQL, Flyway |
| Testes | JUnit, Mockito, MockMvc, HSQLDB em memória, Vitest, Vue Test Utils |
| Frontend | Vue 3, TypeScript, Vite, Vue Router, Pinia 3.0.4 |
| Infraestrutura | Docker Compose, Netlify, Blitz.cloud e PostgreSQL Neon |

## Gerenciamento de estado

O frontend utiliza Pinia para compartilhar o estado de integrantes e escalações entre as telas. O store centraliza o carregamento das listas pela API REST e invalida respostas pendentes após a limpeza geral. Os composables mantêm os estados locais de formulário, carregamento e erros. A persistência e as regras de negócio permanecem no backend Java. Consulte o [README do frontend](frontend/README.md) para mais detalhes.

## Organização

```text
escaltria/
├── backend/     # API, regras de negócio, migrações e testes
├── frontend/    # Interface web Vue
├── docs/        # Documentação técnica e enunciado original
├── scripts/     # Validação automatizada do ambiente
├── .github/     # Workflows de CI e publicação
├── compose.yaml
├── netlify.toml
└── README.md
```

## Execução local com Docker

Com Docker Desktop iniciado e Compose v2 disponível, execute na raiz:

```powershell
git clone https://github.com/fidelmrodriguez/escaltria.git
cd escaltria
Copy-Item .env.example .env
docker compose up --build -d
```

Acesse http://localhost:5173 para a interface e http://localhost:8080/api-docs/index.html para o Swagger. Aguarde a inicialização da API e das migrações. Consulte `docker compose logs -f backend` em caso de dúvida. `docker compose down` encerra os serviços preservando o volume do banco; `docker compose down -v` apaga os dados locais. Não reutilize as credenciais de exemplo em produção.

Em Linux/macOS, substitua `Copy-Item .env.example .env` por `cp .env.example .env`.

## Demonstração pública

| Serviço | Acesso |
| --- | --- |
| Interface | [Netlify](https://escaltria.netlify.app/) |
| API REST | [Integrantes](https://escaltria.fidelmrodriguez.prod.page/api/v1/integrantes) |
| Documentação interativa | [Swagger UI](https://escaltria.fidelmrodriguez.prod.page/api-docs/index.html) |

A demonstração utiliza dados compartilhados e fictícios, sem autenticação. Qualquer visitante pode excluir registros, inclusive pela limpeza geral. Não utilize dados pessoais ou importantes. O backend pode demorar a responder após inatividade no plano gratuito. Para testar com dados isolados, prefira o ambiente Docker local.

## Banco de dados da demonstração

O PostgreSQL em nuvem foi configurado conforme o [guia Neon](docs/neon.md), sem necessidade de instalar o banco localmente. A conexão e a migração V1 foram validadas no PostgreSQL 17.12.

## Desenvolvimento local

O [guia de instalação local](docs/instalacao-local.md) detalha a configuração sem Docker, incluindo PostgreSQL, JDK, Node.js e comandos para Windows, Linux e macOS.

Com JDK 21 instalado, execute no PowerShell, a partir da raiz do repositório:

```powershell
cd backend
.\mvnw.cmd clean test
```

Em Linux/macOS: `cd backend && bash mvnw clean test`.

A suíte não exige PostgreSQL nem Docker. Para executar a API com PostgreSQL, consulte o [README do backend](backend/README.md). A documentação interativa estará em `http://localhost:8080/api-docs/index.html` quando a API estiver em execução.

Para executar a interface de cadastro de integrantes, escalações e consultas, consulte o [README do frontend](frontend/README.md).

## Qualidade e avaliação

| Verificação | Cobertura |
| --- | --- |
| Backend | 144 testes automatizados |
| Frontend | 68 testes automatizados, lint, formatação e build |
| Integração | Sete consultas via HTTP, proxy e persistência após recriação dos containers |

Para reproduzir o cenário funcional, consulte o [roteiro de avaliação](docs/avaliacao.md). Para executar todas as verificações do frontend, use `npm ci` e `npm run check` dentro de `frontend/`.

## Documentação e estado do projeto

Consulte o [índice de documentação](docs/README.md) para conhecer as decisões de negócio, persistência e contratos HTTP. Os sete métodos obrigatórios preservam as assinaturas propostas e processam os dados em Java, sem agregações SQL.

O backend foi validado com 144 testes na etapa de exclusões. O frontend foi validado com 68 testes, incluindo três testes específicos do store Pinia, lint, formatação e build. Ao todo, são 212 testes automatizados aprovados nas respectivas validações. A conexão com PostgreSQL real e a migração V1 foram validadas; cadastros e consultas foram exercitados manualmente pela interface. O backend está publicado no [Blitz](https://escaltria.fidelmrodriguez.prod.page/api/v1/integrantes), com dados preservados no Neon e respostas HTTP verificadas. O [frontend está publicado no Netlify](https://escaltria.netlify.app/). O acesso anônimo, os cadastros e a consulta por data foram exercitados na demonstração publicada. A [integração contínua](docs/ci.md) está configurada; os três jobs foram aprovados na execução do commit `1ddac10`. Os três workflows independentes também foram aprovados no commit `8bcecb3`. Consulte os guias de [backend](docs/deploy-backend.md) e [frontend](docs/deploy-frontend.md).
