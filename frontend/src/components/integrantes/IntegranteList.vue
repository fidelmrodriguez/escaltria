<script setup lang="ts">
import type { Integrante } from '../../types/integrante'
defineProps<{ integrantes: Integrante[] }>()
</script>
<template>
  <p v-if="!integrantes.length" role="status">Nenhum integrante cadastrado.</p>
  <div v-else class="table-scroll">
    <table class="data-table">
      <caption class="sr-only">
        Integrantes cadastrados
      </caption>
      <thead>
        <tr>
          <th scope="col">ID</th>
          <th scope="col">Nome</th>
          <th scope="col">Função</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="integrante in integrantes" :key="integrante.id">
          <td>{{ integrante.id }}</td>
          <td>{{ integrante.nome }}</td>
          <td>{{ integrante.funcao }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
