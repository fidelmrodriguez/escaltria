import { storeToRefs } from 'pinia'
import { useDadosStore } from '../stores/dados'
import { onMounted, onUnmounted, ref } from 'vue'

export function useHistoricoConsulta() {
  const store = useDadosStore()
  const { escalacoes: historico } = storeToRefs(store)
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
      await store.carregarEscalacoes(atual.signal)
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
