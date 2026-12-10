<script setup lang="ts">
import { ref } from 'vue'
import { operacoes, type Operacao } from '../../composables/useConsultas'
import type { Periodo } from '../../types/consulta'
defineProps<{ carregando: boolean }>()
const emit = defineEmits<{ consultar: [Operacao, string, Periodo]; limpar: [] }>()
const operacao = ref<Operacao>('timeDaData'),
  data = ref(''),
  inicial = ref(''),
  final = ref('')
</script>
<template>
  <form
    class="panel form-stack"
    @submit.prevent="
      emit('consultar', operacao, data, {
        dataInicial: inicial || undefined,
        dataFinal: final || undefined,
      })
    "
  >
    <h2>Parâmetros da consulta</h2>
    <div class="field">
      <label for="consulta-operacao">Consulta</label
      ><select id="consulta-operacao" v-model="operacao" @change="emit('limpar')">
        <option v-for="[id, nome] in operacoes" :key="id" :value="id">{{ nome }}</option>
      </select>
    </div>
    <div v-if="operacao === 'timeDaData'" class="field">
      <label for="consulta-data">Data da escalação</label
      ><input id="consulta-data" v-model="data" type="date" required @input="emit('limpar')" />
    </div>
    <template v-else>
      <p>As datas são opcionais e os limites são inclusivos.</p>
      <div class="field">
        <label for="consulta-inicial">Data inicial</label
        ><input id="consulta-inicial" v-model="inicial" type="date" @input="emit('limpar')" />
      </div>
      <div class="field">
        <label for="consulta-final">Data final</label
        ><input id="consulta-final" v-model="final" type="date" @input="emit('limpar')" />
      </div>
    </template>
    <button class="button-primary" type="submit" :disabled="carregando">
      {{ carregando ? 'Consultando…' : 'Consultar' }}
    </button>
  </form>
</template>
