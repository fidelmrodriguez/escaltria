import { onMounted, onUnmounted, ref } from 'vue'
import { escalacaoService } from '../services/escalacaoService'
import { integranteService } from '../services/integranteService'
import { ErroApi } from '../services/api'
import type { Escalacao, EscalacaoRequest } from '../types/escalacao'
import type { Integrante } from '../types/integrante'

export function useEscalacoes() {
  const integrantes = ref<Integrante[]>([])
  const escalacoes = ref<Escalacao[]>([])
  const carregandoIntegrantes = ref(false)
  const carregando = ref(false)
  const salvando = ref(false)
  const erroIntegrantes = ref('')
  const erroLista = ref('')
  const erroCadastro = ref('')
  const campos = ref<Record<string, string>>({})
  const sucesso = ref('')
  let ativo = true
  let consultaIntegrantes: AbortController | undefined
  let consultaTimes: AbortController | undefined

  async function carregarIntegrantes() {
    consultaIntegrantes?.abort()
    const atual = new AbortController()
    consultaIntegrantes = atual
    carregandoIntegrantes.value = true
    erroIntegrantes.value = ''
    try {
      const dados = await integranteService.listar(atual.signal)
      if (!atual.signal.aborted) integrantes.value = dados
    } catch (erro) {
      if (!atual.signal.aborted)
        erroIntegrantes.value =
          erro instanceof Error ? erro.message : 'Falha ao listar integrantes.'
    } finally {
      if (!atual.signal.aborted) carregandoIntegrantes.value = false
    }
  }
  async function carregar() {
    consultaTimes?.abort()
    const atual = new AbortController()
    consultaTimes = atual
    carregando.value = true
    erroLista.value = ''
    try {
      const dados = await escalacaoService.listar(atual.signal)
      if (!atual.signal.aborted) escalacoes.value = dados
    } catch (erro) {
      if (!atual.signal.aborted)
        erroLista.value = erro instanceof Error ? erro.message : 'Falha ao listar escalações.'
    } finally {
      if (!atual.signal.aborted) carregando.value = false
    }
  }
  async function cadastrar(dados: EscalacaoRequest): Promise<boolean> {
    if (salvando.value || carregandoIntegrantes.value || erroIntegrantes.value) return false
    salvando.value = true
    erroCadastro.value = ''
    campos.value = {}
    sucesso.value = ''
    try {
      await escalacaoService.cadastrar(dados)
      if (!ativo) return false
      sucesso.value = 'Escalação cadastrada com sucesso.'
      await carregar()
      return ativo
    } catch (erro) {
      if (!ativo) return false
      erroCadastro.value = erro instanceof Error ? erro.message : 'Falha ao cadastrar escalação.'
      if (erro instanceof ErroApi) campos.value = erro.problema.campos ?? {}
      return false
    } finally {
      salvando.value = false
    }
  }
  onMounted(() => {
    void carregarIntegrantes()
    void carregar()
  })
  onUnmounted(() => {
    ativo = false
    consultaIntegrantes?.abort()
    consultaTimes?.abort()
  })
  return {
    integrantes,
    escalacoes,
    carregandoIntegrantes,
    carregando,
    salvando,
    erroIntegrantes,
    erroLista,
    erroCadastro,
    campos,
    sucesso,
    carregarIntegrantes,
    carregar,
    cadastrar,
  }
}
