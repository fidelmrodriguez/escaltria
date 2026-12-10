<script setup lang="ts">
import { useId } from 'vue'
defineProps<{ title: string; description?: string }>()
const id = useId()
</script>
<template>
  <section class="panel" :aria-labelledby="id">
    <header class="panel-heading">
      <div>
        <h2 :id="id">{{ title }}</h2>
        <p v-if="description" class="panel-description">{{ description }}</p>
      </div>
      <slot name="actions" />
    </header>
    <slot />
  </section>
</template>
