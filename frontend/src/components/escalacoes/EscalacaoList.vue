<script setup lang="ts">
import type { Escalacao } from '../../types/escalacao'
import { useSearch } from '../../composables/useSearch'
import AppSearch from '../ui/AppSearch.vue'
import AppTable from '../ui/AppTable.vue'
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
    <AppTable
      v-else
      caption="Escalações cadastradas"
      :columns="['Data', 'Clube', 'Integrantes', 'Ações']"
    >
      <tr v-for="time in filtered" :key="time.id">
        <td class="date-cell">{{ time.data.split('-').reverse().join('/') }}</td>
        <td>
          <strong>{{ time.clube }}</strong>
        </td>
        <td>
          <span class="tag">{{ time.integrantes.length }} integrantes</span>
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
          <AppDelete
            :label="`Excluir clube ${time.clube}`"
            :caminho="`/clubes?nome=${encodeURIComponent(time.clube)}`"
            :aviso="`Excluir todas as escalações do clube ${time.clube}? Os integrantes serão preservados.`"
            texto="Clube"
            @excluido="emit('excluido')"
          />
        </td>
      </tr>
    </AppTable>
  </template>
</template>
