# Regras de negócio — Escaltria

## Núcleo de consultas

As sete assinaturas públicas do `ApiService` foram preservadas a partir do desafio.
As consultas trabalham sobre listas de objetos Java, sem acesso direto ao banco, agregações SQL
ou dependência de uma sessão JPA para executar os algoritmos.

### Contrato das consultas

| Método | Regra | Sem resultado | Empate |
| --- | --- | --- | --- |
| `timeDaData` | Data exata, com a composição | `null` | Não se aplica: uma escalação por data é a regra prevista para o cadastro |
| `integranteMaisUsado` | Número de escalações em que cada ID participou | `null` | Menor ID |
| `integrantesDoTimeMaisRecorrente` | Frequência da combinação clube + conjunto de IDs | Lista vazia | Menor nome do clube, depois menor sequência ordenada de IDs |
| `funcaoMaisRecorrente` | Número de participações por função | `null` | Menor nome da função |
| `clubeMaisRecorrente` | Número de escalações por clube | `null` | Menor nome do clube |
| `contagemDeClubesNoPeriodo` | Uma ocorrência por escalação do clube | Mapa vazio | Não se aplica |
| `contagemPorFuncao` | Uma ocorrência por integrante de cada escalação | Mapa vazio | Não se aplica |

- Os limites do período são inclusivos. Cada limite omitido deixa o respectivo lado aberto; ambos
  omitidos abrangem todo o histórico. Início posterior ao fim é inválido, mesmo sem registros.
- A consulta por data exige uma data informada, sem aproximação pelo dia ou semana mais próxima.
- O identificador, não o nome ou a referência do objeto, determina a identidade do integrante.
  Homônimos podem coexistir. O modelo impede duplicatas de ID em uma mesma escalação.
- Clube, nome e função não podem ser nulos ou em branco; espaços nas extremidades são removidos.
  A comparação de textos mantém a distinção entre maiúsculas, minúsculas e acentos.
- Na composição recorrente, a ordem de seleção dos integrantes não altera a identidade do time.
  Os nomes são devolvidos em ordem crescente de ID, preservando homônimos; composições vazias
  não participam desse ranking. Para a mesma composição, o representante é a escalação mais antiga.
- Os critérios textuais usam a ordem natural de `String` em Java; as sequências de IDs são
  comparadas numericamente, elemento por elemento, com a menor sequência primeiro quando
  uma é prefixo da outra.
- As consultas pressupõem dados válidos e consistentes: o mesmo ID referencia o mesmo integrante.
  Não modificam a lista recebida nem as composições.

### Decisões para as próximas fases

- Uma escalação por data é uma opção de negócio para tornar a consulta singular por data
  inequívoca; será garantida no cadastro e pela restrição de unicidade no banco.
  O serviço de análise pressupõe essa regra e, caso receba datas repetidas diretamente,
  `timeDaData` retorna a primeira correspondência.
- O cadastro exigirá ao menos um integrante, sem quantidade máxima definida pelo esporte.
  O construtor vazio permanece disponível no domínio para representar cenários de análise.
- Os identificadores das três tabelas e suas chaves estrangeiras serão implementados na
  persistência. O modelo de análise não precisa ser uma entidade JPA.
- A API traduzirá ausência de resultado e erros de validação em respostas HTTP documentadas
  e devolverá DTOs, não os vínculos bidirecionais do domínio.

### Complexidade

Se T é o número de escalações, P o total de participações e K o tamanho máximo de uma
composição, considerando operações médias de mapas hash:

- Consulta exata e contagem/recorrência de clubes: O(T) em tempo.
- Contagem/recorrência de funções e integrante mais usado: O(T + P) em tempo.
- Composição mais recorrente: O(T + P log(K + 1)) em tempo, pela ordenação dos IDs
  de cada composição e comparação das chaves. O espaço auxiliar é O(T + P) no pior caso.
- Os demais rankings mantêm espaço auxiliar proporcional ao número de chaves distintas
  (clubes, funções ou IDs), em vez de criar uma comparação entre cada par de escalações.

## Testes

Para executar a suíte completa, no diretório `backend/`:

```powershell
.\mvnw.cmd test
```

Em Linux/macOS, use `bash mvnw test`. O teste de contexto usa HSQLDB em memória,
disponível apenas no escopo de testes; não requer servidor de banco externo nesta etapa.
Os testes de regras de negócio instanciam diretamente o serviço, sem Spring ou banco.
