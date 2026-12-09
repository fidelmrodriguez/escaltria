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
  O serviço de cadastro coordenará a criação completa em uma transação. Não há limite de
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
dos integrantes serão tratadas também no serviço de cadastro, sem substituir
as garantias relacionais.

## Versionamento

O Flyway é responsável pelas migrações em `src/main/resources/db/migration`.
A versão V1 cria o esquema inicial em um banco vazio, sem dados de demonstração.
As evoluções seguintes serão novas migrações, preservando o histórico e os
checksums registrados pelo Flyway. O Hibernate apenas valida o esquema
(`ddl-auto=validate`); a limpeza do banco pelo Flyway está desabilitada.

O perfil padrão utiliza PostgreSQL e o perfil de teste utiliza HSQLDB em memória.
A mesma migração SQL é aplicada nos dois ambientes, sem scripts paralelos.
As consultas estatísticas permanecem no ApiService, em Java; nenhuma agregação
da regra de negócio será transferida ao banco.

## Validação

No PowerShell, execute `.\mvnw.cmd clean test`.
Os testes de integração de esquema utilizam o perfil test, executam a migração
real no HSQLDB e verificam geração de IDs, homônimos, chaves estrangeiras,
unicidade, validação de textos e remoção de vínculos. Cada teste utiliza uma
transação revertida ao final. Não é necessário instalar PostgreSQL para essa
suíte. A execução contra PostgreSQL real será validada na etapa de integração
da persistência.

Os testes de mapeamento JPA persistem e recuperam o grafo após limpar o
contexto de persistência, exercitam a remoção de composições preservando
integrantes compartilhados e verificam a rejeição de vínculos duplicados.
