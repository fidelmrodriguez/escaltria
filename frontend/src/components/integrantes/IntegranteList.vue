<script setup lang="ts">
import type { Integrante } from '../../types/integrante'
import { useSearch } from '../../composables/useSearch'
import AppSearch from '../ui/AppSearch.vue'
import AppTable from '../ui/AppTable.vue'
import AppFeedback from '../ui/AppFeedback.vue'
import AppAvatar from '../ui/AppAvatar.vue'
const props = defineProps<{ integrantes: Integrante[] }>()
const { query, filtered } = useSearch(
  () => props.integrantes,
  (i) => i.nome + ' ' + i.funcao,
)
</script>
<template>
  <AppFeedback
    v-if="!integrantes.length"
    kind="empty"
    message="Nenhum integrante cadastrado."
    detail="Adicione seu primeiro integrante para começar."
  />
  <template v-else>
    <div class="list-toolbar">
      <AppSearch v-model="query" label="Buscar por nome ou função" />
      <span class="count-label" role="status"
        >{{ filtered.length }} de {{ integrantes.length }} integrantes</span
      >
    </div>
    <AppFeedback
      v-if="!filtered.length"
      kind="empty"
      message="Nenhum integrante encontrado."
      detail="Experimente outro termo de busca."
    />
    <AppTable v-else caption="Integrantes cadastrados" :columns="['ID', 'Nome', 'Função']">
      <tr v-for="integrante in filtered" :key="integrante.id">
        <td class="muted">#{{ integrante.id }}</td>
        <td>
          <span class="person"
            ><AppAvatar :name="integrante.nome" /><strong>{{ integrante.nome }}</strong></span
          >
        </td>
        <td>
          <span class="tag">{{ integrante.funcao }}</span>
        </td>
      </tr>
    </AppTable>
  </template>
</template>
