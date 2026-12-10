<script setup lang="ts">
import PageHeader from '../components/common/PageHeader.vue'
import EscalacaoForm from '../components/escalacoes/EscalacaoForm.vue'
import EscalacaoList from '../components/escalacoes/EscalacaoList.vue'
import { useEscalacoes } from '../composables/useEscalacoes'
const {
  integrantes,
  escalacoes,
  carregandoIntegrantes,
  carregando,
  salvando,
  erroIntegrantes,
  erroLista,
  erroCadastro,
  campos,
  sucesso,
  carregarIntegrantes,
  carregar,
  cadastrar,
} = useEscalacoes()
</script>
<template>
  <section>
    <PageHeader
      title="Escalações"
      description="Monte times selecionando integrantes cadastrados e consulte o histórico."
    />
    <div class="feature-grid">
      <section class="panel" aria-labelledby="esc-cadastro">
        <h2 id="esc-cadastro">Nova escalação</h2>
        <p v-if="carregandoIntegrantes" role="status">Carregando integrantes…</p>
        <div v-if="erroIntegrantes" class="feedback feedback-error" role="alert">
          {{ erroIntegrantes }}
          <button type="button" class="button-secondary" @click="carregarIntegrantes">
            Tentar novamente
          </button>
        </div>
        <p v-if="erroCadastro" class="feedback feedback-error" role="alert">{{ erroCadastro }}</p>
        <p v-if="sucesso" class="feedback feedback-success" role="status">{{ sucesso }}</p>
        <EscalacaoForm
          :integrantes="integrantes"
          :salvando="salvando"
          :indisponivel="carregandoIntegrantes || !!erroIntegrantes"
          :campos="campos"
          :cadastrar="cadastrar"
        />
      </section>
      <section class="panel" aria-labelledby="esc-lista" :aria-busy="carregando">
        <div class="panel-heading">
          <h2 id="esc-lista">Escalações cadastradas</h2>
          <button type="button" class="button-secondary" :disabled="carregando" @click="carregar">
            Atualizar
          </button>
        </div>
        <p v-if="carregando" role="status">Carregando escalações…</p>
        <div v-else-if="erroLista" class="feedback feedback-error" role="alert">
          {{ erroLista }}
          <button type="button" class="button-secondary" @click="carregar">Tentar novamente</button>
        </div>
        <EscalacaoList v-else :escalacoes="escalacoes" />
      </section>
    </div>
  </section>
</template>
