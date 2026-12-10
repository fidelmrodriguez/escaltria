<script setup lang="ts">
import { computed } from 'vue'
const props = defineProps<{ options: string[]; id: string }>()
const unique = computed(() =>
  [...new Set(props.options.filter((value) => value.trim()))].sort((a, b) =>
    a.localeCompare(b, 'pt-BR'),
  ),
)
</script>
<template>
  <datalist :id="id">
    <option v-for="option in unique" :key="option" :value="option" />
  </datalist>
</template>
