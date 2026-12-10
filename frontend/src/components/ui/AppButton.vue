<script setup lang="ts">
import AppIcon from './AppIcon.vue'
withDefaults(
  defineProps<{
    variant?: 'primary' | 'secondary'
    type?: 'button' | 'submit'
    busy?: boolean
    disabled?: boolean
    icon?: 'plus' | 'refresh' | 'search'
  }>(),
  { variant: 'primary', type: 'button' },
)
</script>
<template>
  <button
    :type="type"
    :class="'button-' + variant"
    :disabled="disabled || busy"
    :aria-busy="busy || undefined"
  >
    <span v-if="busy" class="spinner" aria-hidden="true" />
    <AppIcon v-else-if="icon" :name="icon" />
    <slot />
  </button>
</template>
