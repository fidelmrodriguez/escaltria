<script setup lang="ts">
import AppPanel from '../components/ui/AppPanel.vue'
import AppButton from '../components/ui/AppButton.vue'
import AppFeedback from '../components/ui/AppFeedback.vue'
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
      <AppPanel title="Nova escalação">
        <AppFeedback
          v-if="carregandoIntegrantes"
          kind="loading"
          message="Carregando integrantes…"
          detail="O primeiro acesso pode levar alguns instantes."
        />
        <AppFeedback v-if="erroIntegrantes" kind="error" :message="erroIntegrantes"
          ><AppButton variant="secondary" @click="carregarIntegrantes"
            >Tentar novamente</AppButton
          ></AppFeedback
        >
        <AppFeedback v-if="erroCadastro" kind="error" :message="erroCadastro" />
        <AppFeedback v-if="sucesso" kind="success" :message="sucesso" />
        <EscalacaoForm
          :integrantes="integrantes"
          :clubes="escalacoes.map((time) => time.clube)"
          :salvando="salvando"
          :indisponivel="carregandoIntegrantes || !!erroIntegrantes"
          :campos="campos"
          :cadastrar="cadastrar"
        />
      </AppPanel>
      <AppPanel title="Escalações cadastradas" :aria-busy="carregando"
        ><template #actions
          ><AppButton variant="secondary" icon="refresh" :busy="carregando" @click="carregar"
            >Atualizar</AppButton
          ></template
        >
        <AppFeedback
          v-if="carregando"
          kind="loading"
          message="Carregando escalações…"
          detail="O primeiro acesso pode levar alguns instantes."
        />
        <AppFeedback v-else-if="erroLista" kind="error" :message="erroLista"
          ><AppButton variant="secondary" @click="carregar"
            >Tentar novamente</AppButton
          ></AppFeedback
        >
        <EscalacaoList v-else :escalacoes="escalacoes" @excluido="carregar" />
      </AppPanel>
    </div>
  </section>
</template>
