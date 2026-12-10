<script setup lang="ts">
import PageHeader from '../components/common/PageHeader.vue'
import ConsultaForm from '../components/consultas/ConsultaForm.vue'
import ConsultaResultado from '../components/consultas/ConsultaResultado.vue'
import { useConsultas } from '../composables/useConsultas'
const { resultado, erro, vazio, carregando, consultar, limpar } = useConsultas()
</script>
<template>
  <section>
    <PageHeader title="Consultas" description="Análises do histórico de escalações." />
    <div class="feature-grid">
      <ConsultaForm :carregando="carregando" @consultar="consultar" @limpar="limpar" />
      <ConsultaResultado
        :resultado="resultado"
        :erro="erro"
        :vazio="vazio"
        :carregando="carregando"
      />
    </div>
  </section>
</template>
