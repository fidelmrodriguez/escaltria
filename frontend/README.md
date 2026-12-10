# Escaltria — Frontend

Interface web em Vue 3, TypeScript, Vite e Vue Router.

[Visão geral](../README.md) · [Arquitetura](../docs/arquitetura.md) · [Contrato da API](../docs/api.md)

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

`src/views` contém as três telas iniciais; `src/router` define a navegação; `App.vue` é o componente raiz. Os diretórios `components` e `layouts` concentram a interface compartilhada; `services` e `types` concentram a comunicação HTTP e os contratos. Os composables serão introduzidos com as funcionalidades.

## Integração

O Vite encaminha requisições `/api` ao backend local em http://localhost:8080 durante o desenvolvimento. Os cálculos permanecem em Java. A publicação no Netlify e seu proxy serão configurados na etapa de infraestrutura.

## Estado atual

A estrutura inicial e as três rotas estão implementadas. As telas são provisórias, sem cadastros ou consultas funcionais. O layout, os testes de componentes e a camada HTTP estão implementados; a conexão das telas e seus estados será feita nos próximos commits.

## Layout e testes

O layout compartilhado fica em `src/layouts/AppLayout.vue`, com navegação e cabeçalho de página em `src/components/common`. Os estilos globais e tokens visuais ficam em `src/assets/styles/main.css`. As telas utilizam componentes reutilizáveis; ainda não chamam os serviços HTTP.

Execute `npm test` para os testes unitários de componentes (Vitest, Vue Test Utils e jsdom), ou `npm run test:watch` durante o desenvolvimento. Execute `npm run build` para verificar tipos e gerar o bundle. ESLint e Prettier serão configurados em incremento posterior.

## Cliente HTTP

Os serviços tipados cobrem as 13 operações do contrato REST. As requisições usam Fetch e caminhos relativos `/api/v1`; os filtros usam URLSearchParams. `ErroApi` preserva o status HTTP e os detalhes de negócio (campos e IDs), distingue falha de rede e resposta inválida e não oculta cancelamentos ou 404. A tipagem descreve o contrato, sem validação estrutural de JSON em runtime. Os testes simulam Fetch; a integração real será validada com as telas e o PostgreSQL.

## Segurança das dependências

Auditoria de 09/12/2026, após atualização de Vue, Vite, Vitest, Vue TSC e Vue Test Utils: `npm audit --omit=dev` reportou zero vulnerabilidades; `npm audit` reportou quatro moderadas na cadeia de desenvolvimento de Vue Test Utils (js-beautify, editorconfig, glob e minimatch), sem altas ou críticas. Não foram aplicadas substituições transitivas forçadas. Reavaliar com `npm audit` antes da entrega; o resultado depende da base de avisos vigente.
