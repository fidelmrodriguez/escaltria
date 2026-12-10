<script setup lang="ts">
import AppIcon from './AppIcon.vue'
defineProps<{ kind: 'error' | 'success' | 'loading' | 'empty'; message: string; detail?: string }>()
</script>
<template>
  <div :class="['feedback', 'feedback-' + kind]" :role="kind === 'error' ? 'alert' : 'status'">
    <span v-if="kind === 'loading'" class="spinner" aria-hidden="true" />
    <AppIcon v-else :name="kind === 'error' ? 'alert' : kind === 'success' ? 'check' : 'search'" />
    <div class="feedback-copy">
      <strong>{{ message }}</strong>
      <small v-if="detail">{{ detail }}</small>
      <slot />
    </div>
  </div>
</template>
