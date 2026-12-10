<script setup lang="ts">
import { useHistoricoConsulta } from '../composables/useHistoricoConsulta'
import PageHeader from '../components/common/PageHeader.vue'
import ConsultaForm from '../components/consultas/ConsultaForm.vue'
import ConsultaResultado from '../components/consultas/ConsultaResultado.vue'
import { useConsultas } from '../composables/useConsultas'
const historicoConsulta = useHistoricoConsulta()
const { resultado, erro, vazio, carregando, consultar, limpar } = useConsultas()
</script>
<template>
  <section>
    <PageHeader title="Consultas" description="Análises do histórico de escalações." />
    <div class="feature-grid">
      <ConsultaForm
        :historico="historicoConsulta.historico.value"
        :carregando-historico="historicoConsulta.carregando.value"
        :falha-historico="historicoConsulta.falhou.value"
        @recarregar="historicoConsulta.carregar"
        :carregando="carregando"
        @consultar="consultar"
        @limpar="limpar"
      />
      <ConsultaResultado
        :resultado="resultado"
        :erro="erro"
        :vazio="vazio"
        :carregando="carregando"
      />
    </div>
  </section>
</template>
