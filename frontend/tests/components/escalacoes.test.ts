import { createPinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import EscalacoesView from '../../src/views/EscalacoesView.vue'
import { integranteService } from '../../src/services/integranteService'
import { escalacaoService } from '../../src/services/escalacaoService'
import { ErroApi } from '../../src/services/api'
const ana = { id: 1, nome: 'Ana', funcao: 'Ataque' }
const bia = { id: 2, nome: 'Ana', funcao: 'Defesa' }
const time = { id: 1, clube: 'Azul', data: '2026-03-01', integrantes: [ana, bia] }
beforeEach(() => {
  vi.spyOn(integranteService, 'listar').mockResolvedValue([ana, bia])
  vi.spyOn(escalacaoService, 'listar').mockResolvedValue([])
  vi.spyOn(escalacaoService, 'cadastrar').mockResolvedValue(time)
})
afterEach(() => vi.restoreAllMocks())
async function montar() {
  const wrapper = mount(EscalacoesView, { global: { plugins: [createPinia()] } })
  await flushPromises()
  return wrapper
}
async function preencher(wrapper: Awaited<ReturnType<typeof montar>>) {
  await wrapper.get('#esc-clube').setValue(' Azul ')
  await wrapper.get('#esc-data').setValue('2026-03-01')
}
describe('Tela de escalações', () => {
  it('exibe histórico vazio e integrantes distintos por ID', async () => {
    const w = await montar()
    expect(w.text()).toContain('Nenhuma escalação cadastrada')
    expect(w.findAll('input[type=checkbox]')).toHaveLength(2)
    expect(w.text()).toContain('#2')
    w.unmount()
  })
  it('cadastra composição variável e atualiza histórico', async () => {
    const w = await montar()
    await preencher(w)
    for (const checkbox of w.findAll('input[type=checkbox]')) await checkbox.setValue(true)
    vi.mocked(escalacaoService.listar).mockResolvedValue([time])
    await w.get('form').trigger('submit')
    await flushPromises()
    expect(escalacaoService.cadastrar).toHaveBeenCalledWith({
      clube: 'Azul',
      data: '2026-03-01',
      idsIntegrantes: [1, 2],
    })
    expect(w.get('.record-grid').text()).toContain('01/03/2026')
    expect(w.text()).toContain('Escalação cadastrada com sucesso')
    expect((w.get('#esc-clube').element as HTMLInputElement).value).toBe('')
    w.unmount()
  })
  it('rejeita composição vazia', async () => {
    const w = await montar()
    await preencher(w)
    await w.get('form').trigger('submit')
    expect(escalacaoService.cadastrar).not.toHaveBeenCalled()
    expect(w.text()).toContain('pelo menos um integrante')
    w.unmount()
  })
  it('preserva formulário e seleção em conflito de data', async () => {
    vi.mocked(escalacaoService.cadastrar).mockRejectedValue(
      new ErroApi(409, { detail: 'Data já cadastrada' }),
    )
    const w = await montar()
    await preencher(w)
    await w.get('input[type=checkbox]').setValue(true)
    await w.get('form').trigger('submit')
    await flushPromises()
    expect(w.text()).toContain('Data já cadastrada')
    expect((w.get('#esc-clube').element as HTMLInputElement).value).toBe(' Azul ')
    expect((w.get('input[type=checkbox]').element as HTMLInputElement).checked).toBe(true)
    w.unmount()
  })
  it('bloqueia cadastro sem integrantes disponíveis', async () => {
    vi.mocked(integranteService.listar).mockResolvedValue([])
    const w = await montar()
    expect(w.text()).toContain('Nenhum integrante disponível')
    expect((w.get('button[type=submit]').element as HTMLButtonElement).disabled).toBe(true)
    w.unmount()
  })
  it('permite repetir carregamento de integrantes', async () => {
    vi.mocked(integranteService.listar)
      .mockRejectedValueOnce(new Error('API indisponível'))
      .mockResolvedValue([ana])
    const w = await montar()
    expect(w.text()).toContain('API indisponível')
    await w.get('.feedback-error button').trigger('click')
    await flushPromises()
    expect(w.findAll('input[type=checkbox]')).toHaveLength(1)
    w.unmount()
  })
  it('mantém sucesso quando a atualização do histórico falha', async () => {
    const w = await montar()
    await preencher(w)
    await w.get('input[type=checkbox]').setValue(true)
    vi.mocked(escalacaoService.listar).mockRejectedValue(new Error('Falha no histórico'))
    await w.get('form').trigger('submit')
    await flushPromises()
    expect(w.text()).toContain('Escalação cadastrada com sucesso')
    expect(w.text()).toContain('Falha no histórico')
    w.unmount()
  })
})
