<script setup lang="ts">
const links = [
  { to: '/integrantes', label: 'Integrantes' },
  { to: '/escalacoes', label: 'Escalações' },
  { to: '/consultas', label: 'Consultas' },
] as const
</script>

<template>
  <nav class="navigation" aria-label="Navegação principal">
    <RouterLink v-for="link in links" :key="link.to" :to="link.to">
      {{ link.label }}
    </RouterLink>
  </nav>
</template>
