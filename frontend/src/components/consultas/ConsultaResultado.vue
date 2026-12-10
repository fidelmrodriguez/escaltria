<script setup lang="ts">
import { computed } from 'vue'
import type { ResultadoConsulta } from '../../composables/useConsultas'
import AppPanel from '../ui/AppPanel.vue'
import AppFeedback from '../ui/AppFeedback.vue'
const props = defineProps<{
  resultado: ResultadoConsulta | null
  erro: string
  vazio: boolean
  carregando: boolean
}>()
const maximo = computed(() =>
  Math.max(
    1,
    ...(props.resultado?.contagem ? props.resultado.linhas.map((l) => Number(l.valor)) : []),
  ),
)
</script>
<template>
  <AppPanel
    title="Resultado"
    description="Informações calculadas pelo backend a partir do histórico."
    :aria-busy="carregando"
  >
    <AppFeedback v-if="erro" kind="error" :message="erro" />
    <AppFeedback
      v-else-if="carregando"
      kind="loading"
      message="Consultando histórico…"
      detail="O primeiro acesso pode levar alguns instantes."
    />
    <AppFeedback
      v-else-if="vazio"
      kind="empty"
      message="Nenhum resultado encontrado."
      detail="Tente selecionar outro período ou data."
    />
    <div v-else-if="resultado" role="status" class="result-content">
      <h3>{{ resultado.titulo }}</h3>
      <dl class="consulta-resultados">
        <div
          v-for="(linha, indice) in resultado.linhas"
          :key="indice"
          :class="{ 'count-result': resultado.contagem }"
        >
          <dt>{{ linha.rotulo }}</dt>
          <dd>{{ linha.valor }}</dd>
          <dd v-if="resultado.contagem" class="bar-track" aria-hidden="true">
            <span :style="{ width: (Number(linha.valor) / maximo) * 100 + '%' }" />
          </dd>
        </div>
      </dl>
    </div>
    <AppFeedback
      v-else
      kind="empty"
      message="Selecione uma consulta e informe os parâmetros."
      detail="O resultado aparecerá aqui assim que a consulta for concluída."
    />
  </AppPanel>
</template>
