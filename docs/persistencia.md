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
  A camada de cadastro também validará e normalizará os textos.
- A exigência de pelo menos um integrante e a criação da escalação completa
  serão garantidas pelo serviço transacional de cadastro. Não há limite de
  integrantes por esporte.
- A chave única da data e a chave única da composição já fornecem índices
  para os respectivos campos iniciais. Um índice adicional em id_integrante
  apoia buscas de vínculos e a verificação da chave estrangeira.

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
