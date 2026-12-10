# PostgreSQL no Neon

A demonstração utiliza um banco dedicado, separado do ambiente Docker local. Não é necessário instalar PostgreSQL ou Docker para conectar a API ao Neon.

## Provisionamento

1. Acesse https://console.neon.tech/ e crie um projeto `escaltria`.
2. Selecione PostgreSQL 17, se disponível, e uma região próxima à hospedagem da API.
3. Crie ou selecione um banco `escaltria` e uma role com permissão para criar tabelas e índices nesse banco.
4. Em Connect, selecione a conexão direta (sem pooling) para a aplicação e as migrações. Copie os parâmetros de conexão, sem publicá-los.

## Configuração do backend

Em `backend/`, configure no PowerShell os valores fornecidos pelo Neon:

```powershell
$env:DB_URL = 'jdbc:postgresql://HOST_DIRETO/escaltria?sslmode=require'
$env:DB_USER = 'ROLE_DO_NEON'
$segredo = Read-Host 'Senha do Neon' -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $segredo).Password
.\mvnw.cmd spring-boot:run
```

Use o hostname, banco e role reais. Preserve parâmetros adicionais exigidos pelo provedor, quando aplicáveis ao driver JDBC. Não coloque usuário ou senha na URL JDBC, no Git ou em mensagens. O Flyway cria o esquema automaticamente e o Hibernate valida o resultado. Não execute a migração manualmente no SQL Editor.

## Validação

Em outro PowerShell:

```powershell
Invoke-RestMethod http://localhost:8080/api/v1/integrantes
```

No SQL Editor do Neon, execute:

```sql
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' ORDER BY table_name;
```

A migração V1 deve estar aprovada e as tabelas `integrante`, `time_escalado` e `composicao_time` devem existir. Cadastros e consultas foram exercitados na demonstração publicada. Para verificar persistência após reinício, repita o cenário de avaliação em um ambiente isolado. O ambiente Docker continua independente do Neon.

Ao encerrar a API com Ctrl+C, remova as variáveis da sessão se não forem mais necessárias:

```powershell
Remove-Item Env:DB_URL, Env:DB_USER, Env:DB_PASSWORD
Remove-Variable segredo
```

Na hospedagem do backend, configure as mesmas três variáveis no painel de segredos. Nunca disponibilize credenciais ao frontend.
