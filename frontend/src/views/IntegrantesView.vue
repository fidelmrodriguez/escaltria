<script setup lang="ts">
import AppPanel from '../components/ui/AppPanel.vue'
import AppButton from '../components/ui/AppButton.vue'
import AppFeedback from '../components/ui/AppFeedback.vue'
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
      <AppPanel title="Novo integrante">
        <AppFeedback v-if="erroCadastro" kind="error" :message="erroCadastro" />
        <AppFeedback v-if="sucesso" kind="success" :message="sucesso" />
        <IntegranteForm
          :integrantes="integrantes"
          :salvando="salvando"
          :campos="campos"
          :cadastrar="cadastrar"
        />
      </AppPanel>
      <AppPanel title="Integrantes cadastrados" :aria-busy="carregando"
        ><template #actions
          ><AppButton variant="secondary" icon="refresh" :busy="carregando" @click="carregar"
            >Atualizar</AppButton
          ></template
        >
        <AppFeedback
          v-if="carregando"
          kind="loading"
          message="Carregando integrantes…"
          detail="O primeiro acesso pode levar alguns instantes."
        />
        <AppFeedback v-else-if="erroLista" kind="error" :message="erroLista"
          ><AppButton variant="secondary" @click="carregar"
            >Tentar novamente</AppButton
          ></AppFeedback
        >
        <IntegranteList v-else :integrantes="integrantes" @excluido="carregar" />
      </AppPanel>
    </div>
  </section>
</template>
