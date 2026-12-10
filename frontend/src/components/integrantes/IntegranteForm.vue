<script setup lang="ts">
import AppFeedback from '../ui/AppFeedback.vue'
import AppButton from '../ui/AppButton.vue'
import AppField from '../ui/AppField.vue'

import { reactive, ref } from 'vue'
import type { IntegranteRequest } from '../../types/integrante'

const props = defineProps<{
  salvando: boolean
  campos: Record<string, string>
  cadastrar: (dados: IntegranteRequest) => Promise<boolean>
}>()
const dados = reactive({ nome: '', funcao: '' })
const erroLocal = ref('')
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
          :aria-invalid="invalid"
          :aria-describedby="describedBy"
        />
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
          :aria-invalid="invalid"
          :aria-describedby="describedBy"
        />
      </AppField>
      <AppButton icon="plus" :busy="salvando" type="submit">
        {{ salvando ? 'Cadastrando…' : 'Cadastrar integrante' }}
      </AppButton>
    </fieldset>
  </form>
</template>
