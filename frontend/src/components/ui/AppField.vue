<script setup lang="ts">
defineProps<{ id: string; label: string; error?: string }>()
</script>
<template>
  <div class="field">
    <label :for="id">{{ label }}</label>
    <slot :described-by="error ? id + '-error' : undefined" :invalid="!!error" />
    <small v-if="error" :id="id + '-error'" class="field-error">{{ error }}</small>
  </div>
</template>
