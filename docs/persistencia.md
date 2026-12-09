# Persistência relacional

O esquema segue as três tabelas previstas no desafio. A tabela lógica Time
recebe o nome físico `time_escalado` para evitar conflito com o tipo SQL `TIME`.

```mermaid
erDiagram
    TIME_ESCALADO ||--o{ COMPOSICAO_TIME : possui
    INTEGRANTE ||--o{ COMPOSICAO_TIME : participa
    INTEGRANTE {
        bigint id PK
        varchar nome
        varchar funcao
    }
    TIME_ESCALADO {
        bigint id PK
        varchar nome_do_clube
        date data UK
    }
    COMPOSICAO_TIME {
        bigint id PK
        bigint id_time FK
        bigint id_integrante FK
    }
```

## Integridade

- As três chaves primárias são BIGINT, geradas pelo banco (IDENTITY).
- Uma escalação por data é garantida pela restrição de unicidade.
- O par (id_time, id_integrante) é único, permitindo que o mesmo integrante
  participe em datas diferentes, nunca duas vezes na mesma escalação.
- Ambos os vínculos exigem registros existentes. Excluir um time remove suas
  composições, mas não os integrantes; excluir um integrante vinculado é
  impedido pelo banco, preservando o histórico.
- Nome e nome do clube têm limite de 120 caracteres; função, de 80.
  São obrigatórios e não aceitam textos vazios ou compostos somente por espaços.
  As entidades de cadastro validam e normalizam os textos antes da persistência.
- A entidade TimeEntity exige pelo menos um integrante cadastrado.
  O serviço de cadastro coordena a criação completa em uma transação. Não há limite de
  integrantes por esporte.
- A chave única da data e a chave única da composição já fornecem índices
  para os respectivos campos iniciais. Um índice adicional em id_integrante
  apoia buscas de vínculos e a verificação da chave estrangeira.

## Mapeamento JPA

O pacote `persistence.entity` contém IntegranteEntity, TimeEntity e
ComposicaoTimeEntity, cada uma correspondente a uma tabela da migração V1.
As entidades são separadas do modelo de análise em `model`: o ApiService
continua trabalhando com objetos Java sem depender de um contexto de
persistência, Hibernate ou consultas SQL.

TimeEntity é responsável pela criação de seus vínculos, não pela criação
dos integrantes. A composição é mapeada como OneToMany, com cascade e
orphan removal para os vínculos; ComposicaoTimeEntity possui duas
associações ManyToOne, sem propagação de operações para IntegranteEntity.
Assim, remover um time não remove integrantes compartilhados com outros
times. A composição é carregada sob demanda (LAZY) e ordenada pelo
identificador do vínculo. Os vínculos não possuem setter público e a
coleção exposta pelo getter é uma cópia não modificável.

Os dados são validados no momento da construção das entidades e novamente
protegidos pelas restrições do banco. A unicidade da data e a existência
dos integrantes são tratadas também no serviço de cadastro, sem substituir
as garantias relacionais.

## Repositórios e fronteira de leitura

Os repositórios Spring Data JPA oferecem persistência, listagem dos integrantes
por nome e ID, verificação de existência de escalação por data e leitura do
histórico completo em ordem cronológica. A consulta de existência atende
somente à validação do cadastro; não é usada para os cálculos estatísticos.

A leitura do histórico utiliza `@EntityGraph` em TimeRepository para buscar
a composição e seus integrantes em conjunto, evitando o problema N+1.
A classe HistoricoEscalacoes converte todo o grafo em objetos do pacote
`model` dentro de uma transação de leitura. A lista resultante não depende
da sessão do Hibernate. O ApiService recebe todos os times e realiza a
filtragem de período, os agrupamentos e as contagens exclusivamente em Java.

Esse carregamento é intencionalmente integral para cumprir o enunciado.
Em um sistema com histórico muito maior, seria necessário avaliar o volume
de memória e uma estratégia de processamento em lotes sem alterar as regras
de negócio.

## Serviços transacionais de cadastro

IntegranteCadastroService cadastra e lista integrantes. Nomes iguais não
impedem o cadastro, pois a identidade de um integrante é seu ID.

TimeCadastroService valida os IDs recebidos, busca os integrantes em lote
com findAllById e rejeita a seleção inteira se algum ID estiver ausente.
A lista é reconstruída na ordem da seleção. A criação do time e dos vínculos
ocorre na mesma transação, sem criar novamente os integrantes.

Uma consulta prévia detecta datas ocupadas. Como requisições concorrentes
podem passar nessa consulta, a restrição única de data é a proteção
definitiva. O serviço realiza saveAndFlush e converte exclusivamente a
violação identificada da restrição uk_time_escalado_data em um conflito
de escalação. Outras falhas de integridade não são ocultadas.
A exceção interrompe a transação, preservando a atomicidade.

Os resultados dos serviços são objetos independentes do contexto JPA.
MapeadorDominio centraliza as conversões utilizadas pelo histórico e
pelos cadastros; EscalacaoRegistrada inclui o ID da escalação, que não
é necessário no modelo de análise.

## Versionamento

O Flyway é responsável pelas migrações em `backend/src/main/resources/db/migration`.
A versão V1 cria o esquema inicial em um banco vazio, sem dados de demonstração.
As evoluções seguintes serão novas migrações, preservando o histórico e os
checksums registrados pelo Flyway. O Hibernate apenas valida o esquema
(`ddl-auto=validate`); a limpeza do banco pelo Flyway está desabilitada.

O perfil padrão utiliza PostgreSQL e o perfil de teste utiliza HSQLDB em memória.
A mesma migração SQL é aplicada nos dois ambientes, sem scripts paralelos.
As consultas estatísticas permanecem no ApiService, em Java; nenhuma agregação
da regra de negócio será transferida ao banco.

## Validação

No PowerShell, dentro de `backend/`, execute `.\mvnw.cmd clean test`.
Os testes de integração de esquema utilizam o perfil test, executam a migração
real no HSQLDB e verificam geração de IDs, homônimos, chaves estrangeiras,
unicidade, validação de textos e remoção de vínculos. Cada teste utiliza uma
transação revertida ao final. Não é necessário instalar PostgreSQL para essa
suíte. A execução contra PostgreSQL real será validada na etapa de integração
da persistência.

Os testes de mapeamento JPA persistem e recuperam o grafo após limpar o
contexto de persistência, exercitam a remoção de composições preservando
integrantes compartilhados e verificam a rejeição de vínculos duplicados.

Os testes dos repositórios verificam a listagem determinística, a existência
por data e a integração entre o banco e as sete consultas do ApiService.
Um cenário com vários times e integrantes mede apenas os comandos SQL da
leitura, usando as estatísticas do Hibernate, e exige uma única consulta
para carregar e converter todo o histórico.

Os testes unitários com JUnit e Mockito verificam as regras dos serviços
sem utilizar o banco, inclusive a tradução da falha de unicidade concorrente.
O mock maker por subclasses é a estratégia padrão dos testes da aplicação.
O Maven também registra o Mockito como agente de inicialização do JVM de
testes, evitando a necessidade de anexação dinâmica caso o modo inline
seja solicitado. Essa configuração não altera a execução da aplicação.

Os testes CadastrosIntegracaoTest executam os serviços com transações reais
e um banco HSQLDB exclusivo em memória. Não há uma transação de teste
englobando a classe: cada chamada pode concluir sua própria transação.
São verificados os cadastros confirmados, homônimos, participantes repetidos
ou inexistentes, conflitos de data, integração com as análises e rollback
de uma escalação completa após uma violação real de integridade posterior
ao flush. A limpeza é restrita à base descartável dessa classe.

A suíte automatizada não exige Docker nem PostgreSQL local. A compatibilidade
com o PostgreSQL de produção será exercitada na etapa de infraestrutura.
