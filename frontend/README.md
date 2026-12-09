# Escaltria — Frontend

Interface web planejada em Vue 3, TypeScript, Vite e Vue Router.

[Visão geral](../README.md) · [Arquitetura](../docs/arquitetura.md) · [Contrato da API](../docs/api.md)

## Escopo

- Cadastro e listagem de integrantes.
- Montagem de escalações com seleção de integrantes existentes.
- Consulta das sete análises disponibilizadas pelo backend.

## Organização planejada

`src/views` reunirá as telas; `components`, os componentes reutilizáveis; `composables`, os comportamentos reativos; `services` e `types`, a integração HTTP tipada; `router` e `layouts`, a navegação e a estrutura visual. Os cálculos permanecem no backend Java.

A interface deverá tratar carregamento, resultados vazios, erros e sucesso, preservando os dados do formulário em caso de falha. A publicação está prevista no Netlify, com proxy para a API.

## Estado atual

Este diretório contém apenas a documentação inicial. O código Vue, as dependências, os comandos de execução e os testes serão adicionados nos próximos incrementos. Ainda não é possível executar o frontend.
