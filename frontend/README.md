# Escaltria — Frontend

Interface web em Vue 3, TypeScript, Vite e Vue Router.

[Visão geral](../README.md) · [Arquitetura](../docs/arquitetura.md) · [Contrato da API](../docs/api.md)

## Execução local

Requisitos: Node.js 22.12 ou superior (preferencialmente LTS) e npm.

A partir deste diretório, na primeira instalação:

```powershell
npm install
npm run build
npm run dev
```

Acesse http://localhost:5173. Após versionar o package-lock.json, utilize `npm ci` para instalações reproduzíveis. O comando `npm run typecheck` verifica os tipos; `npm run build` verifica os tipos e gera `dist/`.

## Organização

`src/views` contém as três telas iniciais; `src/router` define a navegação; `App.vue` é o componente raiz. Nos próximos incrementos, `components`, `composables`, `layouts`, `services` e `types` serão adicionados conforme a necessidade.

## Integração

O Vite encaminha requisições `/api` ao backend local em http://localhost:8080 durante o desenvolvimento. Os cálculos permanecem em Java. A publicação no Netlify e seu proxy serão configurados na etapa de infraestrutura.

## Estado atual

A estrutura inicial e as três rotas estão implementadas. As telas são provisórias, sem cadastros ou consultas funcionais. A identidade visual, integração HTTP, tratamento de estados e testes serão implementados nos próximos commits.

## Layout e testes

O layout compartilhado fica em `src/layouts/AppLayout.vue`, com navegação e cabeçalho de página em `src/components/common`. Os estilos globais e tokens visuais ficam em `src/assets/styles/main.css`. As telas utilizam componentes reutilizáveis e ainda não possuem integração HTTP.

Execute `npm test` para os testes unitários de componentes (Vitest, Vue Test Utils e jsdom), ou `npm run test:watch` durante o desenvolvimento. Execute `npm run build` para verificar tipos e gerar o bundle. ESLint e Prettier serão configurados em incremento posterior.
