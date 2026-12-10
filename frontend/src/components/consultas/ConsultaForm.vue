<script setup lang="ts">
import AppPanel from '../ui/AppPanel.vue'
import AppButton from '../ui/AppButton.vue'
import AppField from '../ui/AppField.vue'

import { computed, ref } from 'vue'
import { operacoes, type Operacao } from '../../composables/useConsultas'
import type { Periodo } from '../../types/consulta'
import type { Escalacao } from '../../types/escalacao'
const props = defineProps<{
  carregando: boolean
  historico?: Escalacao[]
  carregandoHistorico?: boolean
  falhaHistorico?: boolean
}>()
const datas = computed(() =>
  [...new Set((props.historico ?? []).map((t) => t.data))].sort().reverse(),
)
const formatar = (value: string) => value.split('-').reverse().join('/')
const emit = defineEmits<{ consultar: [Operacao, string, Periodo]; limpar: []; recarregar: [] }>()
const operacao = ref<Operacao>('timeDaData'),
  data = ref(''),
  inicial = ref(''),
  final = ref('')

function escolherData(event: Event) {
  const valor = (event.target as HTMLSelectElement).value
  if (valor) data.value = valor
  emit('limpar')
}

function usarPeriodo() {
  inicial.value = datas.value[datas.value.length - 1] ?? ''
  final.value = datas.value[0] ?? ''
  emit('limpar')
}

function limparPeriodo() {
  inicial.value = ''
  final.value = ''
  emit('limpar')
}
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
      <div class="date-suggestions">
        <small v-if="carregandoHistorico" role="status">Carregando datas cadastradas…</small>
        <template v-else-if="falhaHistorico">
          <small>Não foi possível carregar sugestões. Você pode informar a data manualmente.</small>
          <AppButton variant="secondary" @click="emit('recarregar')">Recarregar datas</AppButton>
        </template>
        <template v-else-if="datas.length">
          <template v-if="operacao === 'timeDaData'">
            <label for="consulta-data-sugerida">Escolher uma escalação cadastrada</label>
            <select
              id="consulta-data-sugerida"
              :value="datas.includes(data) ? data : ''"
              @change="escolherData"
            >
              <option value="">Selecione uma data</option>
              <option v-for="dia in datas" :key="dia" :value="dia">
                {{ formatar(dia) }} — {{ historico?.find((t) => t.data === dia)?.clube }}
              </option>
            </select>
          </template>
          <template v-else>
            <small
              >Histórico disponível: {{ formatar(datas[datas.length - 1]) }} a
              {{ formatar(datas[0]) }}</small
            >
            <AppButton variant="secondary" @click="usarPeriodo"
              >Usar todo o período cadastrado</AppButton
            >
            <AppButton variant="secondary" @click="limparPeriodo">Limpar período</AppButton>
          </template>
        </template>
        <small v-else>Nenhuma data cadastrada. Você pode informar uma data manualmente.</small>
      </div>
      <AppButton icon="search" :busy="carregando" type="submit" :disabled="carregando">
        {{ carregando ? 'Consultando…' : 'Consultar' }}
      </AppButton>
    </form>
  </AppPanel>
</template>
