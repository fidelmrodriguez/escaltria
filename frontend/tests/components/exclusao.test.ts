import { afterEach, describe, expect, it, vi } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import AppDelete from '../../src/components/ui/AppDelete.vue'
import EscalacaoList from '../../src/components/escalacoes/EscalacaoList.vue'
import * as api from '../../src/services/api'

afterEach(() => vi.restoreAllMocks())

describe('Exclusão de registros', () => {
  it('apresenta apenas uma ação de exclusão por escalação', () => {
    const wrapper = mount(EscalacaoList, {
      props: {
        escalacoes: [{ id: 1, clube: 'Azul', data: '2026-03-01', integrantes: [] }],
      },
    })
    const actions = wrapper.findAll('.record-card button')
    expect(actions).toHaveLength(1)
    expect(wrapper.findAll('.desktop-records tbody tr button')).toHaveLength(1)
    expect(actions[0].attributes('aria-label')).toContain('Excluir escalação')
    wrapper.unmount()
  })
  it('não exclui quando a confirmação é cancelada', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(false)
    const requisitar = vi.spyOn(api, 'requisitar')
    const wrapper = mount(AppDelete, {
      props: { label: 'Limpar tudo', caminho: '/dados', aviso: 'Confirmar?' },
    })
    await wrapper.get('button').trigger('click')
    expect(requisitar).not.toHaveBeenCalled()
    wrapper.unmount()
  })

  it('emite evento após exclusão confirmada', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true)
    const requisitar = vi.spyOn(api, 'requisitar').mockResolvedValue(undefined)
    const wrapper = mount(AppDelete, {
      props: { label: 'Limpar tudo', caminho: '/dados', aviso: 'Confirmar?' },
    })
    await wrapper.get('button').trigger('click')
    await flushPromises()
    expect(requisitar).toHaveBeenCalledWith('/dados', { method: 'DELETE' })
    expect(wrapper.emitted('excluido')).toHaveLength(1)
    wrapper.unmount()
  })
})
