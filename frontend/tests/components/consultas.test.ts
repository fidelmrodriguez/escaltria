import { createPinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import ConsultasView from '../../src/views/ConsultasView.vue'
import { consultaService } from '../../src/services/consultaService'
import { escalacaoService } from '../../src/services/escalacaoService'
import { ErroApi } from '../../src/services/api'
beforeEach(() => vi.spyOn(escalacaoService, 'listar').mockResolvedValue([]))
afterEach(() => vi.restoreAllMocks())
const ana = { id: 1, nome: 'Ana', funcao: 'Ataque' }
async function executar(operacao: string, data = '2026-03-01') {
  const w = mount(ConsultasView, { global: { plugins: [createPinia()] } })
  await w.get('select').setValue(operacao)
  if (operacao === 'timeDaData') await w.get('#consulta-data').setValue(data)
  await w.get('form').trigger('submit')
  await flushPromises()
  return w
}
describe('Consultas', () => {
  it('consulta time por data', async () => {
    const spy = vi
      .spyOn(consultaService, 'timeDaData')
      .mockResolvedValue({ clube: 'Azul', data: '2026-03-01', integrantes: [ana] })
    const w = await executar('timeDaData')
    expect(spy).toHaveBeenCalledWith('2026-03-01', expect.any(AbortSignal))
    expect(w.text()).toContain('Azul')
    expect(w.text()).toContain('Ana')
    w.unmount()
  })
  it('exibe integrante mais usado', async () => {
    vi.spyOn(consultaService, 'integranteMaisUsado').mockResolvedValue(ana)
    const w = await executar('integranteMaisUsado')
    expect(w.get('dl').text()).toContain('Ana')
    w.unmount()
  })
  it('exibe composição recorrente', async () => {
    vi.spyOn(consultaService, 'integrantesDoTimeMaisRecorrente').mockResolvedValue(['Ana', 'Bia'])
    const w = await executar('integrantesDoTimeMaisRecorrente')
    expect(w.get('dl').text()).toContain('Bia')
    w.unmount()
  })
  it('exibe função recorrente', async () => {
    vi.spyOn(consultaService, 'funcaoMaisRecorrente').mockResolvedValue({ Função: 'Ataque' })
    const w = await executar('funcaoMaisRecorrente')
    expect(w.get('dl').text()).toContain('Ataque')
    w.unmount()
  })
  it('exibe clube recorrente', async () => {
    vi.spyOn(consultaService, 'clubeMaisRecorrente').mockResolvedValue({ clube: 'Azul' })
    const w = await executar('clubeMaisRecorrente')
    expect(w.get('dl').text()).toContain('Azul')
    w.unmount()
  })
  it('exibe contagem de clubes', async () => {
    vi.spyOn(consultaService, 'contagemDeClubesNoPeriodo').mockResolvedValue({ Azul: 2 })
    const w = await executar('contagemDeClubesNoPeriodo')
    expect(w.get('dd').text()).toBe('2')
    w.unmount()
  })
  it('exibe contagem por função', async () => {
    vi.spyOn(consultaService, 'contagemPorFuncao').mockResolvedValue({ Ataque: 3 })
    const w = await executar('contagemPorFuncao')
    expect(w.get('dd').text()).toBe('3')
    w.unmount()
  })
  it('trata ausência de resultado', async () => {
    vi.spyOn(consultaService, 'timeDaData').mockRejectedValue(new ErroApi(404, {}))
    const w = await executar('timeDaData')
    expect(w.text()).toContain('Nenhum resultado encontrado')
    w.unmount()
  })
  it('rejeita período invertido', async () => {
    const spy = vi.spyOn(consultaService, 'contagemPorFuncao')
    const w = mount(ConsultasView, { global: { plugins: [createPinia()] } })
    await w.get('select').setValue('contagemPorFuncao')
    await w.get('#consulta-inicial').setValue('2026-04-01')
    await w.get('#consulta-final').setValue('2026-03-01')
    await w.get('form').trigger('submit')
    expect(spy).not.toHaveBeenCalled()
    expect(w.text()).toContain('posterior')
    w.unmount()
  })
  it('trata falha de rede', async () => {
    vi.spyOn(consultaService, 'contagemPorFuncao').mockRejectedValue(new Error('API indisponível'))
    const w = await executar('contagemPorFuncao')
    expect(w.get('[role=alert]').text()).toContain('API indisponível')
    w.unmount()
  })
})
