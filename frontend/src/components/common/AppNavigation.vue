<script setup lang="ts">
import AppIcon from '../ui/AppIcon.vue'
const links = [
  { to: '/integrantes', label: 'Integrantes', icon: 'users' },
  { to: '/escalacoes', label: 'Escalações', icon: 'calendar' },
  { to: '/consultas', label: 'Consultas', icon: 'chart' },
] as const
</script>

<template>
  <nav class="navigation" aria-label="Navegação principal">
    <RouterLink v-for="link in links" :key="link.to" :to="link.to">
      <AppIcon :name="link.icon" />{{ link.label }}
    </RouterLink>
  </nav>
</template>
