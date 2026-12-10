# Arquitetura do Escaltria

## Organização do monorepo

O backend Java reside em `backend/`, mantendo os pacotes e contratos originais. O frontend possui sua estrutura inicial em `frontend/`, com dependências e build independentes. A documentação transversal permanece em `docs/`.

## Backend implementado

```text
HTTP → Controllers / DTOs → Serviços → Repositórios JPA → Banco
                              ↓
                     ApiService / domínio
```

As consultas carregam o histórico com os relacionamentos necessários e processam as sete análises em Java. Os cadastros utilizam transações e restrições relacionais para proteger a integridade. O Flyway versiona o esquema; o Hibernate valida sua estrutura. Consulte [persistência](persistencia.md) e [regras de negócio](regras-de-negocio.md).

## Integração

```text
Navegador → Vue / TypeScript → API REST → PostgreSQL
```

O frontend não reproduzirá os algoritmos Java. Durante o desenvolvimento, o proxy do Vite encaminha `/api` para `http://localhost:8080`. As três telas consomem a API. O Docker Compose define PostgreSQL, backend e frontend Nginx, com proxy de mesma origem e volume persistente; a demonstração publicada, com Netlify, hospedagem da API (Blitz, sujeita à disponibilidade) e Neon. A API será acessada por proxy, e as credenciais ficarão exclusivamente no ambiente do backend.

Esses ambientes ainda não foram implantados. A suíte atual utiliza HSQLDB em memória; a compatibilidade operacional com PostgreSQL real será validada na etapa de infraestrutura.
