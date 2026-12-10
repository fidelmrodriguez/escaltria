<script setup lang="ts">
import { computed } from 'vue'
const props = defineProps<{ name: string }>()
const initials = computed(() =>
  props.name
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part.charAt(0).toLocaleUpperCase('pt-BR'))
    .join(''),
)
</script>
<template>
  <span class="avatar" aria-hidden="true">{{ initials }}</span>
</template>
