import type { ProblemaApi } from '../types/api'

export class ErroApi extends Error {
  constructor(
    public readonly status: number,
    public readonly problema: ProblemaApi,
  ) {
    super(problema.detail || problema.title || `Falha na requisição (${status}).`)
    this.name = 'ErroApi'
  }
}

export async function requisitar<T>(caminho: string, opcoes: RequestInit = {}): Promise<T> {
  const headers = new Headers(opcoes.headers)
  headers.set('Accept', 'application/json, application/problem+json')
  if (opcoes.body != null) headers.set('Content-Type', 'application/json')
  let resposta: Response
  try {
    resposta = await fetch(`/api/v1${caminho}`, { ...opcoes, headers })
  } catch (erro) {
    if (opcoes.signal?.aborted || (erro instanceof Error && erro.name === 'AbortError')) throw erro
    throw new ErroApi(0, {
      codigo: 'REDE_INDISPONIVEL',
      detail: 'Não foi possível conectar à API.',
    })
  }
  if (!resposta.ok) {
    const dados: unknown = await resposta.json().catch(() => null)
    const problema =
      dados !== null && typeof dados === 'object' && !Array.isArray(dados)
        ? (dados as ProblemaApi)
        : {}
    throw new ErroApi(resposta.status, problema)
  }
  if (resposta.status === 204) return undefined as T
  try {
    return (await resposta.json()) as T
  } catch (erro) {
    if (opcoes.signal?.aborted || (erro instanceof Error && erro.name === 'AbortError')) throw erro
    throw new ErroApi(resposta.status, {
      codigo: 'RESPOSTA_INVALIDA',
      detail: 'A API retornou uma resposta inválida.',
    })
  }
}
