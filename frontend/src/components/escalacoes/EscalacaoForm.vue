<script setup lang="ts">
import AppSuggestions from '../ui/AppSuggestions.vue'
import AppFeedback from '../ui/AppFeedback.vue'
import AppButton from '../ui/AppButton.vue'
import AppField from '../ui/AppField.vue'

import AppSearch from '../ui/AppSearch.vue'
import AppAvatar from '../ui/AppAvatar.vue'
import { useSearch } from '../../composables/useSearch'
import { computed, ref } from 'vue'
import type { Integrante } from '../../types/integrante'
import type { EscalacaoRequest } from '../../types/escalacao'
const props = defineProps<{
  clubes?: string[]
  integrantes: Integrante[]
  salvando: boolean
  indisponivel: boolean
  campos: Record<string, string>
  cadastrar: (dados: EscalacaoRequest) => Promise<boolean>
}>()
const { query, filtered } = useSearch(
  () => props.integrantes,
  (i) => i.nome + ' ' + i.funcao,
)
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
    <AppFeedback v-if="erroLocal" kind="error" :message="erroLocal" />
    <fieldset class="form-fields" :disabled="salvando">
      <AppField id="esc-clube" label="Clube" :error="campos.clube" v-slot="{ describedBy, invalid }"
        ><input
          id="esc-clube"
          v-model="clube"
          required
          maxlength="120"
          list="clubes-existentes"
          :aria-invalid="invalid"
          :aria-describedby="describedBy"
        />
        <AppSuggestions id="clubes-existentes" :options="clubes ?? []" />
      </AppField>
      <AppField id="esc-data" label="Data" :error="campos.data" v-slot="{ describedBy, invalid }"
        ><input
          id="esc-data"
          v-model="data"
          type="date"
          required
          :aria-invalid="invalid"
          :aria-describedby="describedBy"
        />
      </AppField>
      <fieldset class="member-picker" :disabled="indisponivel">
        <legend>Integrantes ({{ selecionados.length }} selecionados)</legend>
        <p v-if="!integrantes.length">
          Nenhum integrante disponível. Cadastre integrantes primeiro.
        </p>
        <AppSearch v-if="integrantes.length" v-model="query" label="Buscar integrante" />
        <p v-if="integrantes.length && !filtered.length">Nenhum integrante encontrado.</p>
        <label v-for="integrante in filtered" :key="integrante.id" class="member-option">
          <input v-model="ids" type="checkbox" :value="integrante.id" />
          <AppAvatar :name="integrante.nome" /><span
            ><strong>{{ integrante.nome }}</strong
            ><small>{{ integrante.funcao }} (#{{ integrante.id }})</small></span
          >
        </label>
        <small v-if="campos.idsIntegrantes" class="field-error">{{ campos.idsIntegrantes }}</small>
      </fieldset>
      <AppButton
        icon="plus"
        :busy="salvando"
        type="submit"
        :disabled="indisponivel || !integrantes.length"
      >
        {{ salvando ? 'Cadastrando…' : 'Cadastrar escalação' }}
      </AppButton>
    </fieldset>
  </form>
</template>
