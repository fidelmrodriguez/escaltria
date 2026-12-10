<script setup lang="ts">
import { computed, ref } from 'vue'
import type { Integrante } from '../../types/integrante'
import type { EscalacaoRequest } from '../../types/escalacao'
const props = defineProps<{
  integrantes: Integrante[]
  salvando: boolean
  indisponivel: boolean
  campos: Record<string, string>
  cadastrar: (dados: EscalacaoRequest) => Promise<boolean>
}>()
const clube = ref('')
const data = ref('')
const ids = ref<number[]>([])
const erroLocal = ref('')
const selecionados = computed(() =>
  ids.value.filter((id) => props.integrantes.some((i) => i.id === id)),
)
async function enviar() {
  if (props.salvando || props.indisponivel) return
  erroLocal.value = ''
  if (
    !clube.value.trim() ||
    clube.value.trim().length > 120 ||
    !data.value ||
    !selecionados.value.length
  ) {
    erroLocal.value = 'Informe clube, data e pelo menos um integrante.'
    return
  }
  if (
    await props.cadastrar({
      clube: clube.value.trim(),
      data: data.value,
      idsIntegrantes: [...selecionados.value],
    })
  ) {
    clube.value = ''
    data.value = ''
    ids.value = []
  }
}
</script>
<template>
  <form class="form-stack" @submit.prevent="enviar">
    <p v-if="erroLocal" class="feedback feedback-error" role="alert">{{ erroLocal }}</p>
    <fieldset class="form-fields" :disabled="salvando">
      <div class="field">
        <label for="esc-clube">Clube</label
        ><input
          id="esc-clube"
          v-model="clube"
          required
          maxlength="120"
          :aria-invalid="!!campos.clube"
          :aria-describedby="campos.clube ? 'esc-clube-erro' : undefined"
        /><small v-if="campos.clube" id="esc-clube-erro" class="field-error">{{
          campos.clube
        }}</small>
      </div>
      <div class="field">
        <label for="esc-data">Data</label
        ><input
          id="esc-data"
          v-model="data"
          type="date"
          required
          :aria-invalid="!!campos.data"
          :aria-describedby="campos.data ? 'esc-data-erro' : undefined"
        /><small v-if="campos.data" id="esc-data-erro" class="field-error">{{ campos.data }}</small>
      </div>
      <fieldset class="member-picker" :disabled="indisponivel">
        <legend>Integrantes ({{ selecionados.length }} selecionados)</legend>
        <p v-if="!integrantes.length">
          Nenhum integrante disponível. Cadastre integrantes primeiro.
        </p>
        <label v-for="integrante in integrantes" :key="integrante.id" class="member-option">
          <input v-model="ids" type="checkbox" :value="integrante.id" />
          <span>{{ integrante.nome }} — {{ integrante.funcao }} (#{{ integrante.id }})</span>
        </label>
        <small v-if="campos.idsIntegrantes" class="field-error">{{ campos.idsIntegrantes }}</small>
      </fieldset>
      <button class="button-primary" type="submit" :disabled="indisponivel || !integrantes.length">
        {{ salvando ? 'Cadastrando…' : 'Cadastrar escalação' }}
      </button>
    </fieldset>
  </form>
</template>
