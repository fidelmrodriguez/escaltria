<script setup lang="ts">
import { useId } from 'vue'
import AppIcon from './AppIcon.vue'
defineProps<{ label: string }>()
const model = defineModel<string>({ required: true })
const id = useId()
</script>
<template>
  <div class="search-box">
    <label :for="id" class="sr-only">{{ label }}</label>
    <AppIcon name="search" />
    <input :id="id" v-model="model" type="search" :placeholder="label" />
  </div>
</template>
