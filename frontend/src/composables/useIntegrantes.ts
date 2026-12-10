import { storeToRefs } from 'pinia'
import { useDadosStore } from '../stores/dados'
import { onMounted, onUnmounted, ref } from 'vue'
import { ErroApi } from '../services/api'
import { integranteService } from '../services/integranteService'
import type { IntegranteRequest } from '../types/integrante'

export function useIntegrantes() {
  const store = useDadosStore()
  const { integrantes } = storeToRefs(store)
  const carregando = ref(false)
  const salvando = ref(false)
  const erroLista = ref('')
  const erroCadastro = ref('')
  const campos = ref<Record<string, string>>({})
  const sucesso = ref('')
  let consulta: AbortController | undefined
  let ativo = true

  async function carregar() {
    consulta?.abort()
    const atual = new AbortController()
    consulta = atual
    carregando.value = true
    erroLista.value = ''
    try {
      await store.carregarIntegrantes(atual.signal)
    } catch (erro) {
      if (!atual.signal.aborted)
        erroLista.value = erro instanceof Error ? erro.message : 'Falha ao listar integrantes.'
    } finally {
      if (!atual.signal.aborted) carregando.value = false
    }
  }

  async function cadastrar(dados: IntegranteRequest): Promise<boolean> {
    if (salvando.value) return false
    salvando.value = true
    erroCadastro.value = ''
    campos.value = {}
    sucesso.value = ''
    try {
      await integranteService.cadastrar(dados)
      if (!ativo) return false
      sucesso.value = 'Integrante cadastrado com sucesso.'
      await carregar()
      return ativo
    } catch (erro) {
      if (!ativo) return false
      erroCadastro.value = erro instanceof Error ? erro.message : 'Falha ao cadastrar integrante.'
      if (erro instanceof ErroApi) campos.value = erro.problema.campos ?? {}
      return false
    } finally {
      salvando.value = false
    }
  }

  onMounted(carregar)
  onUnmounted(() => {
    ativo = false
    consulta?.abort()
  })
  return {
    integrantes,
    carregando,
    salvando,
    erroLista,
    erroCadastro,
    campos,
    sucesso,
    carregar,
    cadastrar,
  }
}
