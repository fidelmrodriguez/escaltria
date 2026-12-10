import { onMounted, onUnmounted, ref } from 'vue'
import { escalacaoService } from '../services/escalacaoService'
import type { Escalacao } from '../types/escalacao'

export function useHistoricoConsulta() {
  const historico = ref<Escalacao[]>([])
  const carregando = ref(false)
  const falhou = ref(false)
  let controller: AbortController | undefined
  async function carregar() {
    controller?.abort()
    const atual = new AbortController()
    controller = atual
    carregando.value = true
    falhou.value = false
    try {
      const dados = await escalacaoService.listar(atual.signal)
      if (!atual.signal.aborted) historico.value = dados
    } catch {
      if (!atual.signal.aborted) falhou.value = true
    } finally {
      if (!atual.signal.aborted) carregando.value = false
    }
  }
  onMounted(carregar)
  onUnmounted(() => controller?.abort())
  return { historico, carregando, falhou, carregar }
}
