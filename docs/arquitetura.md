# Arquitetura do Escaltria

## Organização do monorepo

O backend Java reside em `backend/`, mantendo os pacotes e contratos originais. O frontend possui sua estrutura em `frontend/`, com dependências e build independentes. A documentação transversal permanece em `docs/`.

## Backend implementado

```text
HTTP → Controllers / DTOs → Serviços → Repositórios JPA → Banco
                              ↓
                     ApiService / domínio
```

As consultas carregam o histórico com os relacionamentos necessários e processam as sete análises em Java. Os cadastros utilizam transações e restrições relacionais para proteger a integridade. O Flyway versiona o esquema; o Hibernate valida sua estrutura. Consulte [persistência](persistencia.md) e [regras de negócio](regras-de-negocio.md).

## Integração

```text
Navegador → Vue / TypeScript → Pinia / serviços HTTP → API REST → PostgreSQL
```

O frontend não reproduz os algoritmos Java. Durante o desenvolvimento, o proxy do Vite encaminha `/api` para `http://localhost:8080`. As três telas consomem a API. O Docker Compose define PostgreSQL, backend e frontend Nginx, com proxy de mesma origem e volume persistente; a demonstração publicada, com Netlify, hospedagem da API (Blitz, sujeita à disponibilidade) e Neon. A API é acessada por proxy, e as credenciais ficam exclusivamente no ambiente do backend.

O backend Blitz e o PostgreSQL Neon estão operacionais, com migração validada e registros preservados. O proxy Netlify está configurado em `netlify.toml` e a demonstração foi publicada. A integração Compose foi aprovada nos workflows documentados em [CI](ci.md). A suíte Java utiliza HSQLDB em memória.

## Estado compartilhado no frontend

O Pinia 3.0.4 é registrado na inicialização do Vue. O store `frontend/src/stores/dados.ts` compartilha as listas reativas de integrantes e escalações; os composables acessam esse estado com `storeToRefs` e mantêm os estados locais de formulário, erro e carregamento. O store utiliza os serviços HTTP existentes e controla versões de requisições e uma geração de limpeza para impedir que respostas obsoletas ou canceladas repovoem as listas. A API continua sendo a fonte oficial dos dados, sem persistência no navegador. Os sete algoritmos e as regras de negócio permanecem em Java. A suíte frontend inclui três testes específicos do store.
