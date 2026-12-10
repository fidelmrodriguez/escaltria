<script setup lang="ts">
import PageHeader from '../components/common/PageHeader.vue'
import IntegranteForm from '../components/integrantes/IntegranteForm.vue'
import IntegranteList from '../components/integrantes/IntegranteList.vue'
import { useIntegrantes } from '../composables/useIntegrantes'
const {
  integrantes,
  carregando,
  salvando,
  erroLista,
  erroCadastro,
  campos,
  sucesso,
  carregar,
  cadastrar,
} = useIntegrantes()
</script>
<template>
  <section>
    <PageHeader
      title="Integrantes"
      description="Cadastre os integrantes que poderão compor suas escalações."
    />
    <div class="feature-grid">
      <section class="panel" aria-labelledby="cadastro-titulo">
        <h2 id="cadastro-titulo">Novo integrante</h2>
        <p v-if="erroCadastro" class="feedback feedback-error" role="alert">{{ erroCadastro }}</p>
        <p v-if="sucesso" class="feedback feedback-success" role="status">{{ sucesso }}</p>
        <IntegranteForm :salvando="salvando" :campos="campos" :cadastrar="cadastrar" />
      </section>
      <section class="panel" aria-labelledby="lista-titulo" :aria-busy="carregando">
        <div class="panel-heading">
          <h2 id="lista-titulo">Integrantes cadastrados</h2>
          <button type="button" class="button-secondary" :disabled="carregando" @click="carregar">
            Atualizar
          </button>
        </div>
        <p v-if="carregando" role="status">Carregando integrantes…</p>
        <div v-else-if="erroLista" class="feedback feedback-error" role="alert">
          {{ erroLista }}
          <button type="button" class="button-secondary" @click="carregar">Tentar novamente</button>
        </div>
        <IntegranteList v-else :integrantes="integrantes" />
      </section>
    </div>
  </section>
</template>
