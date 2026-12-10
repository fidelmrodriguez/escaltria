<script setup lang="ts">
import { ref } from 'vue'
import AppIcon from './AppIcon.vue'
import { requisitar } from '../../services/api'

const props = defineProps<{ label: string; caminho: string; aviso: string; texto?: string }>()
const emit = defineEmits<{ excluido: [] }>()
const ocupado = ref(false)
const erro = ref('')

async function excluir() {
  if (ocupado.value || !window.confirm(props.aviso)) return
  ocupado.value = true
  erro.value = ''
  try {
    await requisitar<void>(props.caminho, { method: 'DELETE' })
    emit('excluido')
  } catch (e) {
    erro.value = e instanceof Error ? e.message : 'Não foi possível excluir.'
  } finally {
    ocupado.value = false
  }
}
</script>

<template>
  <button
    type="button"
    class="delete-action"
    :aria-label="label"
    :title="label"
    :disabled="ocupado"
    @click="excluir"
  >
    <AppIcon name="trash" />{{ texto }}
  </button>
  <small v-if="erro" class="delete-error" role="alert">{{ erro }}</small>
</template>
