import { createPinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import IntegrantesView from '../../src/views/IntegrantesView.vue'
import { integranteService } from '../../src/services/integranteService'
import { ErroApi } from '../../src/services/api'

const ana = { id: 1, nome: 'Ana', funcao: 'Ataque' }
beforeEach(() => {
  vi.spyOn(integranteService, 'listar').mockResolvedValue([])
  vi.spyOn(integranteService, 'cadastrar').mockResolvedValue(ana)
})
afterEach(() => vi.restoreAllMocks())
async function montar() {
  const wrapper = mount(IntegrantesView, { global: { plugins: [createPinia()] } })
  await flushPromises()
  return wrapper
}
async function preencher(wrapper: Awaited<ReturnType<typeof montar>>) {
  await wrapper.get('#integrante-nome').setValue(' Ana ')
  await wrapper.get('#integrante-funcao').setValue(' Ataque ')
  await wrapper.get('form').trigger('submit')
  await flushPromises()
}
describe('Tela de integrantes', () => {
  it('exibe estado vazio', async () => {
    const wrapper = await montar()
    expect(wrapper.text()).toContain('Nenhum integrante cadastrado')
    wrapper.unmount()
  })
  it('lista integrantes com identidade distinta mesmo com nomes iguais', async () => {
    vi.mocked(integranteService.listar).mockResolvedValue([ana, { ...ana, id: 2 }])
    const wrapper = await montar()
    expect(wrapper.findAll('.record-grid > .record-card')).toHaveLength(2)
    wrapper.unmount()
  })
  it('cadastra dados normalizados, atualiza a lista e limpa o formulário', async () => {
    const wrapper = await montar()
    vi.mocked(integranteService.listar).mockResolvedValue([ana])
    await preencher(wrapper)
    expect(integranteService.cadastrar).toHaveBeenCalledWith({ nome: 'Ana', funcao: 'Ataque' })
    expect(wrapper.text()).toContain('Integrante cadastrado com sucesso')
    expect(wrapper.get('.record-grid').text()).toContain('Ana')
    expect((wrapper.get('#integrante-nome').element as HTMLInputElement).value).toBe('')
    wrapper.unmount()
  })
  it('preserva os dados e mostra erros de campo quando o cadastro falha', async () => {
    vi.mocked(integranteService.cadastrar).mockRejectedValue(
      new ErroApi(400, { detail: 'Revise os campos', campos: { nome: 'Nome inválido' } }),
    )
    const wrapper = await montar()
    await preencher(wrapper)
    expect(wrapper.text()).toContain('Nome inválido')
    expect((wrapper.get('#integrante-nome').element as HTMLInputElement).value).toBe(' Ana ')
    wrapper.unmount()
  })
  it('rejeita nome composto apenas de espaços', async () => {
    const wrapper = await montar()
    await wrapper.get('#integrante-nome').setValue('   ')
    await wrapper.get('#integrante-funcao').setValue('Ataque')
    await wrapper.get('form').trigger('submit')
    expect(integranteService.cadastrar).not.toHaveBeenCalled()
    expect(wrapper.text()).toContain('Informe nome e função')
    wrapper.unmount()
  })
  it('permite repetir uma listagem que falhou', async () => {
    vi.mocked(integranteService.listar)
      .mockRejectedValueOnce(new Error('API indisponível'))
      .mockResolvedValue([ana])
    const wrapper = await montar()
    expect(wrapper.text()).toContain('API indisponível')
    await wrapper.get('.feedback-error button').trigger('click')
    await flushPromises()
    expect(wrapper.get('.record-grid').text()).toContain('Ana')
    wrapper.unmount()
  })
  it('mantém sucesso do cadastro mesmo quando a atualização da lista falha', async () => {
    const wrapper = await montar()
    vi.mocked(integranteService.listar).mockRejectedValue(new Error('Falha na listagem'))
    await preencher(wrapper)
    expect(wrapper.text()).toContain('Integrante cadastrado com sucesso')
    expect(wrapper.text()).toContain('Falha na listagem')
    wrapper.unmount()
  })
})
