<script setup lang="ts">
import type { Integrante } from '../../types/integrante'
import { useSearch } from '../../composables/useSearch'
import AppTable from '../ui/AppTable.vue'
import AppSearch from '../ui/AppSearch.vue'
import AppFeedback from '../ui/AppFeedback.vue'
import AppAvatar from '../ui/AppAvatar.vue'
import AppDelete from '../ui/AppDelete.vue'
const emit = defineEmits<{ excluido: [] }>()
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
    <template v-else>
      <div class="desktop-records">
        <AppTable caption="Integrantes cadastrados" :columns="['ID', 'Nome', 'Função', 'Ações']">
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
            <td>
              <AppDelete
                :label="`Excluir ${integrante.nome} (#${integrante.id})`"
                :caminho="`/integrantes/${integrante.id}`"
                aviso="Excluir este integrante? Integrantes vinculados a escalações não podem ser excluídos."
                @excluido="emit('excluido')"
              />
            </td>
          </tr>
        </AppTable>
      </div>
      <ul class="record-grid" aria-label="Integrantes cadastrados">
        <li v-for="integrante in filtered" :key="integrante.id" class="record-card">
          <div class="record-header">
            <AppAvatar :name="integrante.nome" />
            <div class="record-identity">
              <strong>{{ integrante.nome }}</strong>
              <span class="muted">#{{ integrante.id }}</span>
              <span class="tag">{{ integrante.funcao }}</span>
            </div>
            <div class="record-actions">
              <AppDelete
                :label="`Excluir ${integrante.nome} (#${integrante.id})`"
                :caminho="`/integrantes/${integrante.id}`"
                aviso="Excluir este integrante? Integrantes vinculados a escalações não podem ser excluídos."
                @excluido="emit('excluido')"
              />
            </div>
          </div>
        </li>
      </ul>
    </template>
  </template>
</template>
