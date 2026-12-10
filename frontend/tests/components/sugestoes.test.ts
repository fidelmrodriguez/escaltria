import { describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import IntegranteForm from '../../src/components/integrantes/IntegranteForm.vue'
import EscalacaoForm from '../../src/components/escalacoes/EscalacaoForm.vue'
import ConsultaForm from '../../src/components/consultas/ConsultaForm.vue'
import AppSuggestions from '../../src/components/ui/AppSuggestions.vue'

const ana = { id: 1, nome: 'Ana', funcao: 'Ataque' }
const historico = [
  { id: 1, clube: 'Azul', data: '2026-03-01', integrantes: [ana] },
  { id: 2, clube: 'Azul', data: '2026-03-08', integrantes: [ana] },
]

describe('Sugestões de preenchimento', () => {
  it('remove opções vazias e duplicadas', () => {
    const w = mount(AppSuggestions, {
      props: { id: 'lista', options: ['Azul', 'Azul', '', 'Branco'] },
    })
    expect(w.findAll('option').map((o) => o.attributes('value'))).toEqual(['Azul', 'Branco'])
    w.unmount()
  })
  it('avisa sobre nome existente sem bloquear homônimos', async () => {
    const cadastrar = vi.fn().mockResolvedValue(true)
    const w = mount(IntegranteForm, {
      props: { integrantes: [ana], salvando: false, campos: {}, cadastrar },
    })
    await w.get('#integrante-nome').setValue('Ana')
    expect(w.text()).toContain('Já existe integrante com esse nome')
    await w.get('#integrante-funcao').setValue('Defesa')
    await w.get('form').trigger('submit')
    await flushPromises()
    expect(cadastrar).toHaveBeenCalledWith({ nome: 'Ana', funcao: 'Defesa' })
    w.unmount()
  })
  it('sugere clubes existentes sem impedir novos clubes', async () => {
    const cadastrar = vi.fn().mockResolvedValue(true)
    const w = mount(EscalacaoForm, {
      props: {
        clubes: ['Azul'],
        integrantes: [ana],
        salvando: false,
        indisponivel: false,
        campos: {},
        cadastrar,
      },
    })
    expect(w.get('#clubes-existentes option').attributes('value')).toBe('Azul')
    await w.get('#esc-clube').setValue('Verde')
    await w.get('#esc-data').setValue('2026-03-15')
    await w.get('input[type=checkbox]').setValue(true)
    await w.get('form').trigger('submit')
    expect(cadastrar).toHaveBeenCalledWith({
      clube: 'Verde',
      data: '2026-03-15',
      idsIntegrantes: [1],
    })
    w.unmount()
  })
  it('preenche data a partir da escalação existente', async () => {
    const w = mount(ConsultaForm, { props: { historico, carregando: false } })
    await w.get('#consulta-data-sugerida').setValue('2026-03-08')
    expect((w.get('#consulta-data').element as HTMLInputElement).value).toBe('2026-03-08')
    await w.get('form').trigger('submit')
    expect(w.emitted('consultar')?.[0]?.slice(0, 2)).toEqual(['timeDaData', '2026-03-08'])
    w.unmount()
  })
  it('preenche e limpa o período a partir do histórico', async () => {
    const w = mount(ConsultaForm, { props: { historico, carregando: false } })
    await w.get('#consulta-operacao').setValue('contagemPorFuncao')
    const buttons = w.findAll('button')
    await buttons.find((b) => b.text() === 'Usar todo o período cadastrado')!.trigger('click')
    expect((w.get('#consulta-inicial').element as HTMLInputElement).value).toBe('2026-03-01')
    expect((w.get('#consulta-final').element as HTMLInputElement).value).toBe('2026-03-08')
    await buttons.find((b) => b.text() === 'Limpar período')!.trigger('click')
    expect((w.get('#consulta-inicial').element as HTMLInputElement).value).toBe('')
    w.unmount()
  })
  it('permite consulta manual e nova tentativa quando histórico falha', async () => {
    const w = mount(ConsultaForm, { props: { falhaHistorico: true, carregando: false } })
    await w.get('button[type=button]').trigger('click')
    expect(w.emitted('recarregar')).toHaveLength(1)
    await w.get('#consulta-data').setValue('2026-01-01')
    await w.get('form').trigger('submit')
    expect(w.emitted('consultar')?.[0]?.slice(0, 2)).toEqual(['timeDaData', '2026-01-01'])
    w.unmount()
  })
})
