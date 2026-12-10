<script setup lang="ts">
import type { Escalacao } from '../../types/escalacao'
defineProps<{ escalacoes: Escalacao[] }>()
</script>
<template>
  <p v-if="!escalacoes.length">Nenhuma escalação cadastrada.</p>
  <div v-else class="table-scroll">
    <table class="data-table">
      <caption class="sr-only">
        Escalações cadastradas
      </caption>
      <thead>
        <tr>
          <th scope="col">Data</th>
          <th scope="col">Clube</th>
          <th scope="col">Integrantes</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="time in escalacoes" :key="time.id">
          <td>{{ time.data.split('-').reverse().join('/') }}</td>
          <td>{{ time.clube }}</td>
          <td>
            <ul class="composition-list">
              <li v-for="i in time.integrantes" :key="i.id">
                {{ i.nome }} — {{ i.funcao }} (#{{ i.id }})
              </li>
            </ul>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
