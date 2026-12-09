import { createRouter, createWebHistory } from 'vue-router'

export default createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/integrantes' },
    { path: '/integrantes', component: () => import('../views/IntegrantesView.vue') },
    { path: '/escalacoes', component: () => import('../views/EscalacoesView.vue') },
    { path: '/consultas', component: () => import('../views/ConsultasView.vue') },
    { path: '/:pathMatch(.*)*', redirect: '/integrantes' },
  ],
})
