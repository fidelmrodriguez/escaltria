import { createPinia, setActivePinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { useDadosStore } from '../../src/stores/dados'
import { integranteService } from '../../src/services/integranteService'
import { escalacaoService } from '../../src/services/escalacaoService'

const ana = { id: 1, nome: 'Ana', funcao: 'Defesa' }
const time = { id: 1, clube: 'Azul', data: '2026-01-01', integrantes: [ana] }

beforeEach(() => setActivePinia(createPinia()))
afterEach(() => vi.restoreAllMocks())

describe('Estado compartilhado', () => {
  it('compartilha integrantes e escalações entre consumidores', async () => {
    vi.spyOn(integranteService, 'listar').mockResolvedValue([ana])
    vi.spyOn(escalacaoService, 'listar').mockResolvedValue([time])
    const store = useDadosStore()
    const signal = new AbortController().signal
    await store.carregarIntegrantes(signal)
    await store.carregarEscalacoes(signal)
    expect(useDadosStore().integrantes).toEqual([ana])
    expect(useDadosStore().escalacoes).toEqual([time])
    store.limpar()
    expect(store.integrantes).toEqual([])
    expect(store.escalacoes).toEqual([])
  })

  it('ignora respostas anteriores à limpeza', async () => {
    vi.spyOn(integranteService, 'listar').mockResolvedValue([ana])
    const store = useDadosStore()
    const pendente = store.carregarIntegrantes(new AbortController().signal)
    store.limpar()
    await pendente
    expect(store.integrantes).toEqual([])
  })

  it('ignora respostas de consultas canceladas', async () => {
    vi.spyOn(escalacaoService, 'listar').mockResolvedValue([time])
    const store = useDadosStore()
    const controller = new AbortController()
    const pendente = store.carregarEscalacoes(controller.signal)
    controller.abort()
    await pendente
    expect(store.escalacoes).toEqual([])
  })
})
