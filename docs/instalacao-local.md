# Instalação local do Escaltria

Escolha uma das duas modalidades. Ambas usam um banco local independente da demonstração pública; não é necessário criar contas no Neon, Netlify ou Blitz. A primeira instalação exige internet para baixar dependências ou imagens.

## 1. Obter o projeto

Instale [Git](https://git-scm.com/downloads) e execute em um terminal, na pasta em que deseja guardar o projeto:

```sh
git clone https://github.com/fidelmrodriguez/escaltria.git
cd escaltria
```

## 2. Modalidade recomendada: Docker Compose

Instale [Docker Desktop](https://www.docker.com/products/docker-desktop/) no Windows/macOS ou Docker Engine com o plugin Compose v2 no Linux. Inicie o Docker e confira `docker version` e `docker compose version`.

Na raiz, crie o arquivo `.env` apenas se ainda não existir.

Windows (PowerShell):

```powershell
Copy-Item .env.example .env
docker compose up --build -d
docker compose ps
```

Linux/macOS:

```sh
cp .env.example .env
docker compose up --build -d
docker compose ps
```

O Compose inicia PostgreSQL 17, backend Java e frontend Nginx. O banco não publica a porta 5432 no host. As credenciais de exemplo são exclusivamente locais. Aguarde a inicialização da API; consulte `docker compose logs -f backend` (Ctrl+C encerra apenas a visualização dos logs).

| Recurso | Endereço |
| --- | --- |
| Interface | http://localhost:5173 |
| API | http://localhost:8080/api/v1/integrantes |
| Swagger | http://localhost:8080/api-docs/index.html |
| OpenAPI | http://localhost:8080/openapi.json |

`docker compose down` encerra os serviços e preserva os dados. Para voltar, execute `docker compose up -d`. Após alterações no código, use `docker compose up --build -d`. **`docker compose down -v` remove o volume e todos os dados locais**; use apenas quando desejar recriar o banco do zero.

## 3. Modalidade alternativa: instalação nativa, sem Docker

Instale um [JDK 21](https://adoptium.net/), [Node.js 22](https://nodejs.org/) (22.12 ou superior, com npm) e [PostgreSQL 17](https://www.postgresql.org/download/). Use os instaladores apropriados ao sistema operacional. Configure o PATH e JAVA_HOME conforme o instalador; abra um novo terminal. Não é necessário instalar Maven separadamente, pois o projeto inclui Maven Wrapper.

```sh
java -version
javac -version
node -v
npm -v
psql --version
```

### 3.1. Criar o banco local

Inicie o serviço PostgreSQL instalado. Abra `psql -U postgres -h localhost` (ou o SQL Shell/pgAdmin com uma conta administradora local). Em instalações Linux com autenticação peer, pode ser necessário `sudo -u postgres psql`. Execute uma única vez, substituindo a senha de exemplo por uma senha local de sua escolha:

```sql
CREATE ROLE escaltria WITH LOGIN PASSWORD 'escaltria_local';
CREATE DATABASE escaltria OWNER escaltria;
```

Se o usuário ou banco já existir, reutilize-o com as credenciais corretas; não apague um banco existente. O Flyway cria as tabelas automaticamente e o Hibernate valida o esquema. Não execute manualmente a migração V1.

### 3.2. Iniciar o backend (terminal 1)

A partir da raiz do projeto, no Windows:

```powershell
cd backend
$env:DB_URL = 'jdbc:postgresql://localhost:5432/escaltria'
$env:DB_USER = 'escaltria'
$env:DB_PASSWORD = 'escaltria_local'
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```sh
cd backend
export DB_URL='jdbc:postgresql://localhost:5432/escaltria'
export DB_USER='escaltria'
export DB_PASSWORD='escaltria_local'
bash mvnw spring-boot:run
```

Ajuste a senha para coincidir com a criada no banco. As variáveis valem para o terminal atual; o `.env` do Compose não é carregado automaticamente pelo Spring Boot. Aguarde o início da aplicação e abra http://localhost:8080/api/v1/integrantes. Um banco vazio deve retornar `[]`.

### 3.3. Iniciar o frontend (terminal 2)

Abra outro terminal na raiz do repositório:

```sh
cd frontend
npm ci
npm run dev
```

Acesse http://localhost:5173. O Vite encaminha `/api` para `localhost:8080`. Mantenha ambos os terminais abertos. Para encerrar, pressione Ctrl+C em cada terminal; o banco permanece intacto.

## 4. Testes automatizados

Os testes Java usam HSQLDB em memória e não exigem PostgreSQL nem Docker. A partir da raiz, no Windows:

```powershell
cd backend
.\mvnw.cmd clean test
```

Linux/macOS: `cd backend && bash mvnw clean test`.

Em outro terminal na raiz:

```sh
cd frontend
npm ci
npm run check
```

As últimas validações locais aprovaram 144 testes Java e 68 testes frontend (212 ao todo), incluindo três testes do store Pinia, além de lint, formatação, tipos e build. Para validação funcional, siga o [roteiro de avaliação](avaliacao.md). O [workflow Compose](ci.md) também exercita as consultas e persistência.

## 5. Solução de problemas

| Sintoma | Verificação |
| --- | --- |
| Docker indisponível | Inicie Docker Desktop ou o serviço Docker e confira Compose v2. |
| Porta 8080 ou 5173 ocupada | Encerre a instância anterior ou o serviço conflitante. Não execute Compose e a instalação nativa simultaneamente nas mesmas portas. |
| Falha de conexão PostgreSQL | Confira serviço, porta 5432, banco, usuário e senha no terminal do backend. |
| Falha de autenticação após editar `.env` | O volume existente mantém as credenciais da primeira inicialização. Restaure as credenciais corretas; não remova o volume se precisar dos dados. |
| Erro de versão Java ou Node | Confira `java -version`, `javac -version`, `node -v` e PATH/JAVA_HOME. |
| Interface retorna erro de API | Abra o endpoint local de integrantes e confira logs do backend; no modo nativo, mantenha a API na porta 8080 para o proxy Vite. |
| Falha ao baixar dependências | Confira conexão, proxy corporativo e acesso aos repositórios Maven/npm ou Docker. |

## 6. Dados e exclusões

Use dados fictícios. A exclusão de integrante vinculado é rejeitada; excluir escalações preserva os integrantes. **Limpar tudo** remove os registros do banco conectado, mas não as tabelas nem o histórico Flyway. A demonstração pública é compartilhada e não tem autenticação: qualquer visitante pode alterar ou excluir os registros. Prefira o ambiente local para avaliações reproduzíveis.

[Voltar ao README](../README.md) · [Backend](../backend/README.md) · [Frontend](../frontend/README.md)
