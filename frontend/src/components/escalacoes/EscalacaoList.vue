<script setup lang="ts">
import type { Escalacao } from '../../types/escalacao'
import { useSearch } from '../../composables/useSearch'
import AppTable from '../ui/AppTable.vue'
import AppSearch from '../ui/AppSearch.vue'
import AppFeedback from '../ui/AppFeedback.vue'
import AppDelete from '../ui/AppDelete.vue'
const emit = defineEmits<{ excluido: [] }>()
const props = defineProps<{ escalacoes: Escalacao[] }>()
const { query, filtered } = useSearch(
  () => props.escalacoes,
  (t) =>
    [
      t.clube,
      t.data,
      t.data.split('-').reverse().join('/'),
      ...t.integrantes.map((i) => i.nome + ' ' + i.funcao),
    ].join(' '),
)
</script>
<template>
  <AppFeedback
    v-if="!escalacoes.length"
    kind="empty"
    message="Nenhuma escalação cadastrada."
    detail="Monte seu primeiro time para iniciar o histórico."
  />
  <template v-else>
    <div class="list-toolbar">
      <AppSearch v-model="query" label="Buscar clube, data ou integrante" />
      <span class="count-label" role="status"
        >{{ filtered.length }} de {{ escalacoes.length }} escalações</span
      >
    </div>
    <AppFeedback v-if="!filtered.length" kind="empty" message="Nenhuma escalação encontrada." />
    <template v-else>
      <div class="desktop-records">
        <AppTable
          caption="Escalações cadastradas"
          :columns="['Data', 'Clube', 'Integrantes', 'Ações']"
        >
          <tr v-for="time in filtered" :key="time.id">
            <td class="date-cell">{{ time.data.split('-').reverse().join('/') }}</td>
            <td>
              <strong>{{ time.clube }}</strong>
            </td>
            <td>
              <span class="tag"
                >{{ time.integrantes.length }}
                {{ time.integrantes.length === 1 ? 'integrante' : 'integrantes' }}</span
              >
              <ul class="composition-list">
                <li v-for="i in time.integrantes" :key="i.id">
                  {{ i.nome }} — {{ i.funcao }} (#{{ i.id }})
                </li>
              </ul>
            </td>
            <td>
              <AppDelete
                :label="`Excluir escalação ${time.clube} de ${time.data}`"
                :caminho="`/times/${time.id}`"
                aviso="Excluir esta escalação definitivamente?"
                @excluido="emit('excluido')"
              />
            </td>
          </tr>
        </AppTable>
      </div>
      <ul class="record-grid" aria-label="Escalações cadastradas">
        <li v-for="time in filtered" :key="time.id" class="record-card">
          <div class="record-header">
            <div class="record-identity">
              <strong>{{ time.clube }}</strong>
              <time class="muted" :datetime="time.data">{{
                time.data.split('-').reverse().join('/')
              }}</time>
              <span class="tag"
                >{{ time.integrantes.length }}
                {{ time.integrantes.length === 1 ? 'integrante' : 'integrantes' }}</span
              >
            </div>
            <div class="record-actions">
              <AppDelete
                :label="`Excluir escalação ${time.clube} de ${time.data}`"
                :caminho="`/times/${time.id}`"
                aviso="Excluir esta escalação definitivamente?"
                @excluido="emit('excluido')"
              />
            </div>
          </div>
          <ul class="composition-list record-composition">
            <li v-for="i in time.integrantes" :key="i.id">
              {{ i.nome }} — {{ i.funcao }} (#{{ i.id }})
            </li>
          </ul>
        </li>
      </ul>
    </template>
  </template>
</template>
