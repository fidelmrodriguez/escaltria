<script setup lang="ts">
import AppSuggestions from '../ui/AppSuggestions.vue'
import AppFeedback from '../ui/AppFeedback.vue'
import AppButton from '../ui/AppButton.vue'
import AppField from '../ui/AppField.vue'

import { computed, reactive, ref } from 'vue'
import type { Integrante, IntegranteRequest } from '../../types/integrante'

const props = defineProps<{
  integrantes?: Integrante[]
  salvando: boolean
  campos: Record<string, string>
  cadastrar: (dados: IntegranteRequest) => Promise<boolean>
}>()
const dados = reactive({ nome: '', funcao: '' })
const erroLocal = ref('')
const matches = computed(() =>
  (props.integrantes ?? []).filter(
    (i) =>
      i.nome.trim().toLocaleLowerCase('pt-BR') === dados.nome.trim().toLocaleLowerCase('pt-BR') &&
      dados.nome.trim(),
  ),
)
async function enviar() {
  if (props.salvando) return
  const nome = dados.nome.trim()
  const funcao = dados.funcao.trim()
  erroLocal.value = ''
  if (!nome || !funcao || nome.length > 120 || funcao.length > 80) {
    erroLocal.value = 'Informe nome e função dentro dos limites indicados.'
    return
  }
  if (await props.cadastrar({ nome, funcao })) {
    dados.nome = ''
    dados.funcao = ''
  }
}
</script>

<template>
  <form class="form-stack" @submit.prevent="enviar">
    <AppFeedback v-if="erroLocal" kind="error" :message="erroLocal" />
    <fieldset :disabled="salvando" class="form-fields">
      <AppField
        id="integrante-nome"
        label="Nome"
        :error="campos.nome"
        v-slot="{ describedBy, invalid }"
      >
        <input
          id="integrante-nome"
          v-model="dados.nome"
          required
          maxlength="120"
          autocomplete="off"
          list="nomes-existentes"
          :aria-invalid="invalid"
          :aria-describedby="describedBy"
        />
        <AppSuggestions id="nomes-existentes" :options="(integrantes ?? []).map((i) => i.nome)" />
        <small v-if="matches.length" class="suggestion-note" role="status"
          >Já existe integrante com esse nome:
          {{ matches.map((i) => i.funcao + ' (#' + i.id + ')').join(', ') }}. Você ainda pode
          cadastrar outro integrante.</small
        >
      </AppField>
      <AppField
        id="integrante-funcao"
        label="Função"
        :error="campos.funcao"
        v-slot="{ describedBy, invalid }"
      >
        <input
          id="integrante-funcao"
          v-model="dados.funcao"
          required
          maxlength="80"
          placeholder="Ex.: Atacante"
          list="funcoes-existentes"
          :aria-invalid="invalid"
          :aria-describedby="describedBy"
        />
        <AppSuggestions
          id="funcoes-existentes"
          :options="(integrantes ?? []).map((i) => i.funcao)"
        />
      </AppField>
      <AppButton icon="plus" :busy="salvando" type="submit">
        {{ salvando ? 'Cadastrando…' : 'Cadastrar integrante' }}
      </AppButton>
    </fieldset>
  </form>
</template>
