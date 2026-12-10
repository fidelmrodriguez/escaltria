# API REST do Escaltria

A base dos endpoints é `/api/v1`. Os corpos de requisição e resposta bem-sucedida
utilizam JSON. Os controladores recebem e devolvem DTOs, sem serializar entidades
JPA. Validações HTTP não substituem as invariantes dos serviços e da persistência.

## Integrantes

| Método | Caminho | Resultado |
| --- | --- | --- |
| POST | /api/v1/integrantes | 201 Created, integrante cadastrado e cabeçalho Location |
| GET | /api/v1/integrantes | 200 OK, lista ordenada por nome e ID |
| GET | /api/v1/integrantes/{id} | 200 OK, integrante identificado pelo ID; 404 se inexistente |

### Cadastro

Envie `Content-Type: application/json`.

```json
{
  "nome": "Ana",
  "funcao": "Ataque"
}
```

Nome e função são obrigatórios, com limites de 120 e 80 caracteres,
respectivamente, após remover espaços nas extremidades. Homônimos são permitidos.
O ID é gerado pelo banco e não faz parte dos dados de cadastro.

Exemplo de resposta 201 Created, com `Location: /api/v1/integrantes/42`:

```json
{
  "id": 42,
  "nome": "Ana",
  "funcao": "Ataque"
}
```

A listagem devolve um array dessas representações ou `[]` quando não há
integrantes. O ID utilizado na consulta individual deve ser um inteiro positivo.

## Erros esperados

Os erros tratados pela camada web utilizam Problem Details (RFC 9457),
com o tipo de conteúdo `application/problem+json`.
O campo adicional `codigo` identifica a categoria do erro para clientes da API.
Erros de validação incluem `campos`, um mapa de nomes de campos para mensagens.
O corpo não inclui valores rejeitados, stack traces nem detalhes do desserializador.

| HTTP | Código | Situação |
| --- | --- | --- |
| 400 | VALIDACAO | Campos obrigatórios ausentes ou acima dos limites |
| 400 | CORPO_INVALIDO | Corpo ausente ou JSON ilegível |
| 400 | PARAMETRO_INVALIDO | ID que não representa um inteiro positivo |
| 404 | RECURSO_NAO_ENCONTRADO | Integrante inexistente |

Exemplo de resposta 400:

```json
{
  "type": "about:blank",
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Revise os campos informados.",
  "instance": "/api/v1/integrantes",
  "codigo": "VALIDACAO",
  "campos": {
    "funcao": "Informe a função.",
    "nome": "Informe o nome."
  }
}
```

## Testes

No PowerShell, a partir do diretório `backend/`:

```powershell
.\mvnw.cmd "-Dtest=IntegranteControllerTest,IntegranteCadastroServiceTest" test
.\mvnw.cmd clean test
```

Os testes HTTP utilizam MockMvc em configuração isolada do controlador,
com serviços simulados pelo Mockito; exercitam serialização, validação,
códigos de status e localização do recurso cadastrado. Os testes do serviço
verificam o mapeamento e o acesso ao repositório. A suíte completa também
inclui os testes de integração da persistência com HSQLDB.

## Times

| Método | Caminho | Resultado |
| --- | --- | --- |
| POST | /api/v1/times | 201, escalação e Location |
| GET | /api/v1/times | 200, lista por data crescente |
| GET | /api/v1/times/{id} | 200 ou 404 |

Cadastro: `{"clube":"Azul","data":"2026-03-01","idsIntegrantes":[1,2]}`.
Clube obrigatório (até 120 caracteres após normalização), data ISO e lista não vazia de IDs positivos e distintos.
Resposta: `{"id":1,"clube":"Azul","data":"2026-03-01","integrantes":[{"id":1,"nome":"Ana","funcao":"Ataque"}]}` (exemplo com um integrante).
Data ocupada retorna 409 `ESCALACAO_CONFLITO`; IDs inexistentes retornam 422 `INTEGRANTES_NAO_ENCONTRADOS` com `ids`.
IDs duplicados retornam 400 `PARAMETRO_INVALIDO`. A criação é atômica.


## Consultas estatísticas

Todos os caminhos abaixo usam GET e o prefixo `/api/v1/consultas`.

| Caminho | Resposta 200 (exemplo) |
| --- | --- |
| /time-da-data?data=2026-03-01 | {"data":"2026-03-01","clube":"Azul","integrantes":[{"id":1,"nome":"Ana","funcao":"Ataque"}]} |
| /integrante-mais-usado | {"id":1,"nome":"Ana","funcao":"Ataque"} |
| /integrantes-do-time-mais-recorrente | ["Ana","Bia"] |
| /funcao-mais-recorrente | {"Função":"Ataque"} |
| /clube-mais-recorrente | {"clube":"Azul"} |
| /contagem-de-clubes | {"Azul":2} |
| /contagem-por-funcao | {"Ataque":3} |

Exceto a consulta por data exata (parâmetro `data` obrigatório), todas aceitam
`dataInicial` e `dataFinal` opcionais e inclusivos, no formato ISO AAAA-MM-DD.
Intervalos invertidos e datas inválidas retornam 400 `PARAMETRO_INVALIDO`.
Resultados singulares inexistentes retornam 404; a composição vazia retorna `[]`
e contagens vazias retornam `{}`. Cada requisição válida carrega o histórico uma
vez por meio de HistoricoEscalacoes e delega o cálculo ao ApiService em Java.
Os testes HTTP usam o ApiService real e simulam somente o carregamento do histórico.

## Integração HTTP com persistência

`ApiIntegracaoTest` utiliza o contexto MVC completo com MockMvc, serviços e repositórios reais, Flyway e um banco HSQLDB em memória exclusivo (`escaltria-api-test`). Não utiliza mocks nem transação externa de teste. Os registros são removidos após cada cenário, respeitando as chaves estrangeiras.

Os cinco cenários cobrem o fluxo de cadastro e as sete consultas, filtro inclusivo, rejeição de integrante inexistente sem gravação parcial, conflito de data preservando a escalação original, validação de cadastro e contratos de histórico vazio. O teste não substitui a futura validação com PostgreSQL e servidor HTTP publicado.

Execução isolada (dentro de `backend/`): `./mvnw -Dtest=ApiIntegracaoTest test` (Windows: `.\mvnw.cmd -Dtest=ApiIntegracaoTest test`).

## Contrato OpenAPI e documentação interativa

Com a aplicação em execução (PostgreSQL configurado), acesse:

- Swagger UI: http://localhost:8080/api-docs/index.html
- Contrato OpenAPI 3.0.3: http://localhost:8080/openapi.json

Os endereços seguem a porta e o contexto em que o backend foi implantado.
Expanda uma operação, selecione **Try it out**, informe os parâmetros ou o JSON
e execute. Os cadastros POST alteram os dados da instância em uso.

O contrato é versionado em [openapi.json](../backend/src/main/resources/static/openapi.json)
e descreve as 17 operações, parâmetros, exemplos, respostas de sucesso e erros
de negócio previstos. Pode também ser importado em clientes compatíveis com
OpenAPI. O Swagger UI é distribuído como WebJar pelo Maven, sem CDN nem validação
remota; após o build, a interface não exige conexão com serviços externos.

Optamos por um contrato explícito, separado dos controladores, para documentar
as regras de negócio e os formatos de resposta que não seriam inferidos
automaticamente (por exemplo, mapas dinâmicos, limites de período e erros de domínio).
O teste `ApiDocumentacaoTest` compara as rotas e verbos publicados com os
mapeamentos reais e verifica a disponibilidade dos recursos da interface.
Alterações de formatos e respostas também devem atualizar o contrato e os
testes correspondentes; a comparação de rotas não valida todo o schema.

Execução isolada no Windows (dentro de `backend/`): `.\mvnw.cmd -Dtest=ApiDocumentacaoTest test`.

## Exclusão de registros

- `DELETE /api/v1/integrantes/{id}`: exclui integrante sem vínculos; retorna 409 se vinculado.
- `DELETE /api/v1/times/{id}`: exclui escalação e sua composição.
- `DELETE /api/v1/clubes?nome=...`: exclui as escalações do clube informado, preservando integrantes.
- `DELETE /api/v1/dados`: limpa os registros das três tabelas em uma transação, preservando o esquema.

Sucesso: HTTP 204. Registro inexistente: HTTP 404 nas exclusões individuais. A demonstração pública compartilha dados entre visitantes; as ações exigem confirmação na interface, mas não constituem controle de acesso.
