# Roteiro de avaliação

## Acesso rápido

- [Aplicação publicada](https://escaltria.netlify.app/).
- [Swagger UI](https://escaltria.fidelmrodriguez.prod.page/api-docs/index.html).
- [Integração contínua](https://github.com/fidelmrodriguez/escaltria/actions).

A demonstração é pública e compartilhada: utilize somente dados fictícios. O backend pode demorar a responder na primeira visita devido à suspensão por inatividade do plano gratuito. Para resultados reproduzíveis, utilize um ambiente local novo, conforme o [guia de instalação local](instalacao-local.md).

## Cenário reproduzível

Em um banco local vazio, cadastre os integrantes Ana (Atacante), Bruno (Goleiro) e Carla (Atacante), nessa ordem. Na tela Escalações, cadastre:

| Data | Clube | Integrantes |
| --- | --- | --- |
| 01/03/2027 | Azul | Ana, Bruno |
| 08/03/2027 | Azul | Bruno, Ana |
| 15/03/2027 | Verde | Ana, Carla |

Na tela Consultas, use o período de 01/03/2027 a 15/03/2027, exceto na consulta por data.

| Consulta | Resultado esperado |
| --- | --- |
| Time da data (08/03/2027) | Azul, Bruno e Ana |
| Integrante mais usado | Ana |
| Integrantes do time mais recorrente | Ana e Bruno |
| Função mais recorrente | Atacante |
| Clube mais recorrente | Azul |
| Contagem de clubes | Azul: 2; Verde: 1 |
| Contagem por função | Atacante: 4; Goleiro: 2 |

Experimente também um período sem registros, um intervalo invertido e uma segunda escalação na mesma data. O sistema deve informar ausência de resultados ou rejeitar os parâmetros inválidos, conforme o contrato da API. Reinicie os containers sem remover o volume e confira os registros novamente.

## Exclusões (somente em ambiente local descartável)

Após validar as consultas e a persistência, tente excluir Ana: a API deve rejeitar a operação enquanto houver vínculos. Exclua uma escalação e confira que seus integrantes continuam cadastrados. Confira que as demais escalações permanecem intactas. O clube é um atributo histórico, não um cadastro independente. Use **Limpar tudo**, confirme e verifique que integrantes, escalações e consultas ficam vazios. Cadastre um novo integrante para confirmar que a estrutura permanece funcional.

## Rastreabilidade dos requisitos

| Requisito do desafio | Implementação / evidência |
| --- | --- |
| Sete métodos de tratamento de dados | `ApiService`, testes Java e [regras de negócio](regras-de-negocio.md) |
| Processamento em Java, sem agregações SQL | Núcleo de análise e carregamento do histórico via JPA |
| Três tabelas e chaves estrangeiras | Migração Flyway V1 e [persistência](persistencia.md) |
| Cadastro de integrantes e times | Serviços transacionais, controllers REST e telas Vue |
| API das sete consultas | [Contrato HTTP](api.md) e Swagger UI |
| Três telas funcionais | Integrantes, Escalações e Consultas |
| Testes automatizados | 144 testes backend e 68 frontend (212 no total), incluindo três testes do store Pinia; integração Compose |
| Evolução incremental | Histórico Git e workflows de CI |

## Verificação automatizada

Backend (JDK 21): `cd backend` e `./mvnw clean test` (Windows: `.\mvnw.cmd clean test`).

Frontend (Node 22): `cd frontend`, `npm ci`, `npm run check`. Consulte o README do frontend para lint e formatação.

O workflow Docker Compose valida automaticamente as sete consultas, o proxy HTTP e a persistência após recriar os containers. Seu script pressupõe um banco vazio; não execute sobre a demonstração pública nem sobre dados que deseja preservar.
