import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import { ref } from 'vue'
import AppButton from '../../src/components/ui/AppButton.vue'
import AppPanel from '../../src/components/ui/AppPanel.vue'
import AppFeedback from '../../src/components/ui/AppFeedback.vue'
import IntegranteList from '../../src/components/integrantes/IntegranteList.vue'
import EscalacaoForm from '../../src/components/escalacoes/EscalacaoForm.vue'
import { useSearch } from '../../src/composables/useSearch'

describe('Componentes compartilhados', () => {
  it('bloqueia ações enquanto uma operação está em andamento', () => {
    const w = mount(AppButton, { props: { busy: true }, slots: { default: 'Salvar' } })
    expect(w.get('button').attributes('disabled')).toBeDefined()
    expect(w.get('button').attributes('aria-busy')).toBe('true')
    w.unmount()
  })

  it('associa painel ao título e renderiza ações pelo slot', () => {
    const w = mount(AppPanel, {
      props: { title: 'Histórico' },
      slots: { actions: '<button>Atualizar</button>' },
    })
    expect(w.get('section').attributes('aria-labelledby')).toBe(w.get('h2').attributes('id'))
    expect(w.get('button').text()).toBe('Atualizar')
    w.unmount()
  })

  it('anuncia erros como alertas e carregamento como status', async () => {
    const w = mount(AppFeedback, { props: { kind: 'error', message: 'Falha' } })
    expect(w.get('[role=alert]').text()).toBe('Falha')
    await w.setProps({ kind: 'loading', message: 'Carregando' })
    expect(w.get('[role=status]').text()).toBe('Carregando')
    w.unmount()
  })

  it('filtra dados reativos sem distinção de acentos e caixa', () => {
    const items = ref(['João', 'Ana'])
    const { query, filtered } = useSearch(items, (item) => item)
    query.value = ' JOAO '
    expect(filtered.value).toEqual(['João'])
    items.value.push('João Silva')
    expect(filtered.value).toEqual(['João', 'João Silva'])
  })

  it('mostra apenas integrantes correspondentes à busca', async () => {
    const w = mount(IntegranteList, {
      props: {
        integrantes: [
          { id: 1, nome: 'João', funcao: 'Ataque' },
          { id: 2, nome: 'Ana', funcao: 'Defesa' },
        ],
      },
    })
    await w.get('input[type=search]').setValue('defesa')
    expect(w.findAll('.record-grid > .record-card')).toHaveLength(1)
    expect(w.findAll('.desktop-records tbody tr')).toHaveLength(1)
    expect(w.get('.desktop-records tbody').text()).toContain('Ana')
    expect(w.get('.record-card').text()).toContain('Ana')
    expect(w.get('.record-card').text()).not.toContain('João')
    await w.get('input[type=search]').setValue('inexistente')
    expect(w.text()).toContain('Nenhum integrante encontrado')
    expect(w.findAll('.record-card')).toHaveLength(0)
    w.unmount()
  })

  it('preserva seleção de integrante quando a busca oculta uma opção', async () => {
    const w = mount(EscalacaoForm, {
      props: {
        integrantes: [
          { id: 1, nome: 'Ana', funcao: 'Ataque' },
          { id: 2, nome: 'Bia', funcao: 'Defesa' },
        ],
        salvando: false,
        indisponivel: false,
        campos: {},
        cadastrar: async () => false,
      },
    })
    await w.get('input[type=checkbox]').setValue(true)
    await w.get('input[type=search]').setValue('Bia')
    expect(w.findAll('input[type=checkbox]')).toHaveLength(1)
    expect(w.text()).toContain('1 selecionados')
    await w.get('input[type=search]').setValue('')
    expect((w.get('input[type=checkbox]').element as HTMLInputElement).checked).toBe(true)
    w.unmount()
  })
})
