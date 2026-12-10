<script setup lang="ts">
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
    <p v-if="erroLocal" class="feedback feedback-error" role="alert">{{ erroLocal }}</p>
    <fieldset :disabled="salvando" class="form-fields">
      <div class="field">
        <label for="integrante-nome">Nome</label>
        <input
          id="integrante-nome"
          v-model="dados.nome"
          required
          maxlength="120"
          autocomplete="off"
          :aria-invalid="!!campos.nome"
          :aria-describedby="campos.nome ? 'nome-erro' : undefined"
        />
        <small v-if="campos.nome" id="nome-erro" class="field-error">{{ campos.nome }}</small>
      </div>
      <div class="field">
        <label for="integrante-funcao">Função</label>
        <input
          id="integrante-funcao"
          v-model="dados.funcao"
          required
          maxlength="80"
          placeholder="Ex.: Atacante"
          :aria-invalid="!!campos.funcao"
          :aria-describedby="campos.funcao ? 'funcao-erro' : undefined"
        />
        <small v-if="campos.funcao" id="funcao-erro" class="field-error">{{ campos.funcao }}</small>
      </div>
      <button class="button-primary" type="submit">
        {{ salvando ? 'Cadastrando…' : 'Cadastrar integrante' }}
      </button>
    </fieldset>
  </form>
</template>
