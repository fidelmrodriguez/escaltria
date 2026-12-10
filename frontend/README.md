# Escaltria — Frontend

Interface web em Vue 3, TypeScript, Vite, Vue Router e Pinia 3.0.4.

[Visão geral](../README.md) · [Arquitetura](../docs/arquitetura.md) · [Contrato da API](../docs/api.md)

[Instalação local completa](../docs/instalacao-local.md)

## Execução local

Requisitos: Node.js 22.12 ou superior (preferencialmente LTS) e npm.

A partir deste diretório, na primeira instalação:

```powershell
npm ci
npm run build
npm run dev
```

Acesse http://localhost:5173. O package-lock.json versionado permite instalações reproduzíveis com `npm ci`. O comando `npm run typecheck` verifica os tipos; `npm run build` verifica os tipos e gera `dist/`.

## Organização

`src/views` contém as três telas iniciais; `src/router` define a navegação; `App.vue` é o componente raiz. Os diretórios `components` e `layouts` concentram a interface compartilhada; `services` e `types` concentram a comunicação HTTP e os contratos. O diretório `stores` concentra o estado compartilhado; os composables coordenam os fluxos das funcionalidades e os estados locais.

## Integração

O Vite encaminha requisições `/api` ao backend local em http://localhost:8080 durante o desenvolvimento. Os cálculos permanecem em Java. O proxy de produção está definido no `netlify.toml` da raiz, antes do fallback da SPA. Consulte o [guia de publicação no Netlify](../docs/deploy-frontend.md).

## Estado atual

As três telas estão implementadas e integradas à API. A validação local da etapa de integração do Pinia aprovou 68 testes, lint, formatação, TypeScript e build.

## Layout e testes

O layout compartilhado fica em `src/layouts/AppLayout.vue`, com navegação e cabeçalho de página em `src/components/common`. Os estilos globais e tokens visuais ficam em `src/assets/styles/main.css`. A tela de integrantes utiliza componentes reutilizáveis e o composable useIntegrantes para chamar os serviços HTTP.

Execute `npm test` para os testes unitários de componentes (Vitest, Vue Test Utils e jsdom), ou `npm run test:watch` durante o desenvolvimento. Execute `npm run build` para verificar tipos e gerar o bundle. ESLint e Prettier padronizam a análise estática e a formatação. Execute `npm run lint`, `npm run format:check` e `npm run check` para validar o frontend. Use `npm run format` para aplicar a formatação.

## Cliente HTTP

Os serviços tipados cobrem as 16 operações do contrato REST. As requisições usam Fetch e caminhos relativos `/api/v1`; os filtros usam URLSearchParams. `ErroApi` preserva o status HTTP e os detalhes de negócio (campos e IDs), distingue falha de rede e resposta inválida e não oculta cancelamentos ou 404. A tipagem descreve o contrato, sem validação estrutural de JSON em runtime. Os testes simulam Fetch; a integração real pode ser exercitada com as telas e o PostgreSQL.

## Segurança das dependências

Auditoria de 09/12/2026, após atualização de Vue, Vite, Vitest, Vue TSC e Vue Test Utils: `npm audit --omit=dev` reportou zero vulnerabilidades; `npm audit` reportou quatro moderadas na cadeia de desenvolvimento de Vue Test Utils (js-beautify, editorconfig, glob e minimatch), sem altas ou críticas. Não foram aplicadas substituições transitivas forçadas. Após a configuração de lint, a auditoria reportou dez moderadas exclusivamente na cadeia de desenvolvimento, incluindo typescript-eslint, e aviso de descontinuação do ESLint 9.39.1. A auditoria de produção continuou zerada. Reavaliar com `npm audit` antes da entrega; o resultado depende da base de avisos vigente.

## Integrantes

A tela permite cadastrar nome e função, listar integrantes por ID e atualizar a lista. Validações locais complementam as validações da API; erros preservam o formulário e uma falha na atualização da lista não invalida um cadastro bem-sucedido. Os testes simulam os serviços HTTP. Para validar a integração real, execute o backend com PostgreSQL conforme seu README.

## Escalações

A montagem permite selecionar integrantes existentes por ID, sem limite fixo de participantes. O formulário preserva os dados em caso de erro; conflitos de data são tratados pela API. A listagem apresenta a composição de cada time. Os testes simulam os serviços HTTP; a integração real depende do backend e PostgreSQL.

## Consultas

A tela oferece as sete operações REST, com data obrigatória para time da data e limites opcionais inclusivos nas demais. O composable cancela consultas obsoletas e distingue ausência de resultado de falhas HTTP. Os cálculos permanecem no backend. Os testes simulam os serviços; a integração real pode ser exercitada no ambiente local.

## Exclusões

O componente `AppDelete` centraliza a confirmação das exclusões. É possível excluir integrantes sem vínculos, escalações individuais. O botão **Limpar tudo** remove os registros do banco conectado, preservando seu esquema. Use somente dados fictícios na demonstração compartilhada.

## Docker

O Dockerfile gera o bundle com Node 22 e o serve com Nginx. O proxy `/api/` encaminha para o serviço backend do Compose antes do fallback da SPA. Consulte as instruções na raiz.

### Componentes compartilhados

Os componentes em `src/components/ui` centralizam botões, ícones, painéis,
campos, mensagens de estado, busca, avatares e tabelas. Props tipadas, slots,
`defineModel` e `useId` mantêm os contratos explícitos e a acessibilidade.
O composable `useSearch` filtra somente os registros já carregados, sem
alterar os dados nem gerar requisições adicionais. As análises continuam
sendo realizadas no backend; as barras de contagem são apenas representação visual.

As sugestões de nomes, funções e clubes reutilizam os registros já carregados.
São opcionais: não impedem homônimos nem novos clubes ou funções. A tela de
consultas carrega o histórico para sugerir datas existentes e preencher o
intervalo disponível, mantendo a digitação manual inclusive em caso de falha.

### Estado compartilhado

O Pinia centraliza as listas de integrantes e escalações em `src/stores/dados.ts`.
Os composables mantêm os estados de formulário, erros e carregamento locais.
As telas continuam consultando a API ao entrar e após alterações; a API é a fonte
oficial dos dados. A limpeza geral invalida respostas pendentes e esvazia o store.
Não há persistência de dados no navegador. Os três testes específicos do store ficam em `tests/stores/dados.test.ts`.
