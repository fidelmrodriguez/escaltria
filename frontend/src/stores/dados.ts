import { defineStore } from 'pinia'
import { ref } from 'vue'
import { integranteService } from '../services/integranteService'
import { escalacaoService } from '../services/escalacaoService'
import type { Integrante } from '../types/integrante'
import type { Escalacao } from '../types/escalacao'

export const useDadosStore = defineStore('dados', () => {
  const integrantes = ref<Integrante[]>([])
  const escalacoes = ref<Escalacao[]>([])
  let geracao = 0
  let versaoIntegrantes = 0
  let versaoEscalacoes = 0

  async function carregarIntegrantes(signal: AbortSignal) {
    const atual = ++versaoIntegrantes
    const inicio = geracao
    const dados = await integranteService.listar(signal)
    if (!signal.aborted && inicio === geracao && atual === versaoIntegrantes)
      integrantes.value = dados
  }

  async function carregarEscalacoes(signal: AbortSignal) {
    const atual = ++versaoEscalacoes
    const inicio = geracao
    const dados = await escalacaoService.listar(signal)
    if (!signal.aborted && inicio === geracao && atual === versaoEscalacoes)
      escalacoes.value = dados
  }

  function limpar() {
    geracao++
    integrantes.value = []
    escalacoes.value = []
  }

  return { integrantes, escalacoes, carregarIntegrantes, carregarEscalacoes, limpar }
})
