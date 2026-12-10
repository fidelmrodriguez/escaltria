<script setup lang="ts">
import AppPanel from '../ui/AppPanel.vue'
import AppButton from '../ui/AppButton.vue'
import AppField from '../ui/AppField.vue'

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
  <AppPanel title="Parâmetros da consulta" description="Escolha uma das sete análises disponíveis.">
    <form
      class="form-stack"
      @submit.prevent="
        emit('consultar', operacao, data, {
          dataInicial: inicial || undefined,
          dataFinal: final || undefined,
        })
      "
    >
      <AppField id="consulta-operacao" label="Consulta"
        ><select id="consulta-operacao" v-model="operacao" @change="emit('limpar')">
          <option v-for="[id, nome] in operacoes" :key="id" :value="id">{{ nome }}</option>
        </select>
      </AppField>
      <AppField v-if="operacao === 'timeDaData'" id="consulta-data" label="Data da escalação"
        ><input id="consulta-data" v-model="data" type="date" required @input="emit('limpar')" />
      </AppField>
      <template v-else>
        <p>As datas são opcionais e os limites são inclusivos.</p>
        <AppField id="consulta-inicial" label="Data inicial"
          ><input id="consulta-inicial" v-model="inicial" type="date" @input="emit('limpar')" />
        </AppField>
        <AppField id="consulta-final" label="Data final"
          ><input id="consulta-final" v-model="final" type="date" @input="emit('limpar')" />
        </AppField>
      </template>
      <AppButton icon="search" :busy="carregando" type="submit" :disabled="carregando">
        {{ carregando ? 'Consultando…' : 'Consultar' }}
      </AppButton>
    </form>
  </AppPanel>
</template>
