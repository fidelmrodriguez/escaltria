import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { requisitar, ErroApi } from '../../src/services/api'
import { integranteService } from '../../src/services/integranteService'
import { escalacaoService } from '../../src/services/escalacaoService'
import { consultaService } from '../../src/services/consultaService'

const fetchMock = vi.fn<typeof fetch>()
beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})
afterEach(() => vi.unstubAllGlobals())

function responder(dados: unknown, status = 200) {
  fetchMock.mockResolvedValue(new Response(JSON.stringify(dados), { status }))
}

describe('Cliente HTTP', () => {
  it('preserva os detalhes de validação da API', async () => {
    responder(
      { codigo: 'VALIDACAO', detail: 'Revise os campos.', campos: { nome: 'Obrigatório' } },
      400,
    )
    await expect(requisitar('/integrantes')).rejects.toMatchObject({
      status: 400,
      problema: { campos: { nome: 'Obrigatório' } },
    })
  })
  it('preserva os IDs inexistentes', async () => {
    responder({ codigo: 'INTEGRANTES_NAO_ENCONTRADOS', ids: [99] }, 422)
    await expect(
      escalacaoService.cadastrar({ clube: 'Azul', data: '2026-03-01', idsIntegrantes: [99] }),
    ).rejects.toMatchObject({ status: 422, problema: { ids: [99] } })
  })
  it('não oculta respostas 404', async () => {
    responder({}, 404)
    await expect(consultaService.timeDaData('2026-03-01')).rejects.toMatchObject({ status: 404 })
  })
  it('trata falha de rede', async () => {
    fetchMock.mockRejectedValue(new TypeError('offline'))
    await expect(requisitar('/integrantes')).rejects.toMatchObject({
      status: 0,
      problema: { codigo: 'REDE_INDISPONIVEL' },
    })
  })
  it('trata erro HTTP sem JSON', async () => {
    fetchMock.mockResolvedValue(new Response('erro', { status: 502 }))
    await expect(requisitar('/integrantes')).rejects.toBeInstanceOf(ErroApi)
  })
  it('rejeita resposta de sucesso sem JSON', async () => {
    fetchMock.mockResolvedValue(new Response('<html>'))
    await expect(requisitar('/integrantes')).rejects.toMatchObject({
      problema: { codigo: 'RESPOSTA_INVALIDA' },
    })
  })
  it('preserva cancelamento da requisição', async () => {
    const controller = new AbortController()
    const erro = new Error('cancelado')
    erro.name = 'AbortError'
    fetchMock.mockRejectedValue(erro)
    await expect(integranteService.listar(controller.signal)).rejects.toBe(erro)
    expect(fetchMock.mock.calls[0][1]?.signal).toBe(controller.signal)
  })
})

describe('Serviços de cadastro', () => {
  it('envia cadastro de integrante em JSON', async () => {
    const dados = { nome: 'Ana', funcao: 'Ataque' }
    responder({ id: 1, ...dados }, 201)
    expect(await integranteService.cadastrar(dados)).toEqual({ id: 1, ...dados })
    const [url, opcoes] = fetchMock.mock.calls[0]
    expect(url).toBe('/api/v1/integrantes')
    expect(opcoes?.method).toBe('POST')
    expect(opcoes?.body).toBe(JSON.stringify(dados))
    expect(new Headers(opcoes?.headers).get('Content-Type')).toBe('application/json')
  })
  it('envia cadastro de escalação com IDs', async () => {
    const dados = { clube: 'Azul', data: '2026-03-01', idsIntegrantes: [2, 1] }
    responder({}, 201)
    await escalacaoService.cadastrar(dados)
    expect(fetchMock.mock.calls[0][0]).toBe('/api/v1/times')
    expect(fetchMock.mock.calls[0][1]?.body).toBe(JSON.stringify(dados))
  })
  it.each([
    [() => integranteService.listar(), '/integrantes'],
    [() => integranteService.buscar(7), '/integrantes/7'],
    [() => escalacaoService.listar(), '/times'],
    [() => escalacaoService.buscar(7), '/times/7'],
  ] as const)('utiliza a rota de leitura %s', async (executar, rota) => {
    responder([])
    await executar()
    expect(fetchMock.mock.calls[0][0]).toBe(`/api/v1${rota}`)
  })
})

describe('Serviço de consultas', () => {
  it.each([
    [consultaService.integranteMaisUsado, 'integrante-mais-usado'],
    [consultaService.integrantesDoTimeMaisRecorrente, 'integrantes-do-time-mais-recorrente'],
    [consultaService.funcaoMaisRecorrente, 'funcao-mais-recorrente'],
    [consultaService.clubeMaisRecorrente, 'clube-mais-recorrente'],
    [consultaService.contagemDeClubesNoPeriodo, 'contagem-de-clubes'],
    [consultaService.contagemPorFuncao, 'contagem-por-funcao'],
  ] as const)('encaminha os limites para %s', async (executar, rota) => {
    responder({})
    await executar({ dataInicial: '2026-03-01', dataFinal: '2026-03-31' })
    expect(fetchMock.mock.calls[0][0]).toBe(
      `/api/v1/consultas/${rota}?dataInicial=2026-03-01&dataFinal=2026-03-31`,
    )
  })
  it('omite limites vazios e aceita apenas data final', async () => {
    responder({})
    await consultaService.contagemPorFuncao({ dataInicial: '', dataFinal: '2026-03-31' })
    expect(fetchMock.mock.calls[0][0]).toBe(
      '/api/v1/consultas/contagem-por-funcao?dataFinal=2026-03-31',
    )
  })
  it('não acrescenta query vazia', async () => {
    responder({})
    await consultaService.contagemPorFuncao()
    expect(fetchMock.mock.calls[0][0]).toBe('/api/v1/consultas/contagem-por-funcao')
  })
  it('consulta data exata', async () => {
    responder({})
    await consultaService.timeDaData('2026-03-01')
    expect(fetchMock.mock.calls[0][0]).toBe('/api/v1/consultas/time-da-data?data=2026-03-01')
  })
})
