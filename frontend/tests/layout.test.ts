import { createPinia } from 'pinia'
import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import AppLayout from '../src/layouts/AppLayout.vue'
import PageHeader from '../src/components/common/PageHeader.vue'

async function montarLayout() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: ['/integrantes', '/escalacoes', '/consultas'].map((path) => ({
      path,
      component: { template: '<div />' },
    })),
  })
  await router.push('/integrantes')
  await router.isReady()
  return mount(AppLayout, {
    global: { plugins: [router, createPinia()] },
    slots: { default: '<p>Conteúdo da tela</p>' },
  })
}

describe('Layout principal', () => {
  it('apresenta os três destinos de navegação', async () => {
    const wrapper = await montarLayout()
    expect(wrapper.findAll('nav a').map((link) => link.attributes('href'))).toEqual([
      '/integrantes',
      '/escalacoes',
      '/consultas',
    ])
    wrapper.unmount()
  })

  it('identifica a rota atual de forma acessível', async () => {
    const wrapper = await montarLayout()
    expect(wrapper.get('nav a[aria-current="page"]').text()).toBe('Integrantes')
    wrapper.unmount()
  })

  it('renderiza o conteúdo no elemento principal', async () => {
    const wrapper = await montarLayout()
    expect(wrapper.get('main').text()).toBe('Conteúdo da tela')
    expect(wrapper.get('.skip-link').attributes('href')).toBe('#conteudo')
    wrapper.unmount()
  })
})

describe('Cabeçalho de página', () => {
  it('apresenta título e descrição recebidos por props', () => {
    const wrapper = mount(PageHeader, { props: { title: 'Consultas', description: 'Histórico' } })
    expect(wrapper.get('h1').text()).toBe('Consultas')
    expect(wrapper.get('p').text()).toBe('Histórico')
    wrapper.unmount()
  })
})
