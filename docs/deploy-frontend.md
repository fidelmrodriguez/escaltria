# Publicação do frontend no Netlify

O frontend é publicado independentemente do backend. Importe o repositório `fidelmrodriguez/escaltria`, branch `main`, no Netlify. A configuração versionada em `netlify.toml` na raiz define:

| Configuração | Valor |
| --- | --- |
| Base directory | `frontend` |
| Build command | `npm run build` |
| Publish directory (relativo à base) | `dist` |
| Node.js | 22 |

Mantenha o Package directory vazio. Não configure credenciais do Neon no Netlify. O lockfile versionado mantém as dependências reproduzíveis.

## Proxy e navegação

O proxy `/api/*` encaminha requisições para `https://escaltria.fidelmrodriguez.prod.page/api/:splat`, antes do fallback da SPA. A URL permanece na mesma origem do frontend; não é necessário habilitar CORS para esse fluxo. O proxy do Vite e o Nginx do Compose permanecem independentes.

## Validação após publicação

1. Abra a URL pública do Netlify em janela anônima.
2. Verifique `/api/v1/integrantes` e `/api/v1/times` na mesma origem: devem retornar JSON, não HTML.
3. Abra e recarregue `/integrantes`, `/escalacoes` e `/consultas` diretamente.
4. Cadastre um integrante fictício, monte uma escalação em data livre e execute as sete consultas.
5. Confira os registros após recarregar a página.

O backend gratuito pode entrar em repouso após 30 minutos. A primeira requisição pode demorar ou falhar por timeout enquanto a API inicia; aguarde e tente novamente. Não utilize dados pessoais reais na demonstração pública sem autenticação.

A publicação no Netlify e o fluxo de cadastro e consulta foram validados na demonstração. Após alterações, repita as verificações acima.
