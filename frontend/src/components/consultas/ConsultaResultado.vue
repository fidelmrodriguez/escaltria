<script setup lang="ts">
import type { ResultadoConsulta } from '../../composables/useConsultas'
defineProps<{
  resultado: ResultadoConsulta | null
  erro: string
  vazio: boolean
  carregando: boolean
}>()
</script>
<template>
  <section class="panel" :aria-busy="carregando">
    <h2>Resultado</h2>
    <p v-if="erro" class="feedback feedback-error" role="alert">{{ erro }}</p>
    <p v-else-if="carregando" role="status">Consultando histórico…</p>
    <p v-else-if="vazio" role="status">Nenhum resultado encontrado.</p>
    <div v-else-if="resultado" role="status">
      <h3>{{ resultado.titulo }}</h3>
      <dl class="consulta-resultados">
        <div v-for="(linha, indice) in resultado.linhas" :key="indice">
          <dt>{{ linha.rotulo }}</dt>
          <dd>{{ linha.valor }}</dd>
        </div>
      </dl>
    </div>
    <p v-else>Selecione uma consulta e informe os parâmetros.</p>
  </section>
</template>
