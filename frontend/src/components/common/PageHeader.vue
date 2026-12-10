<script setup lang="ts">
defineProps<{ title: string; description: string }>()
</script>

<template>
  <header class="page-header">
    <span class="eyebrow">GESTÃO DE EQUIPES</span>
    <h1>{{ title }}</h1>
    <p>{{ description }}</p>
  </header>
</template>
