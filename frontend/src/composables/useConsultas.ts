import { onUnmounted, ref } from 'vue'
import { consultaService } from '../services/consultaService'
import { ErroApi } from '../services/api'
import type { Periodo } from '../types/consulta'
export const operacoes = [
  ['timeDaData', 'Time da data'],
  ['integranteMaisUsado', 'Integrante mais usado'],
  ['integrantesDoTimeMaisRecorrente', 'Integrantes do time mais recorrente'],
  ['funcaoMaisRecorrente', 'Função mais recorrente'],
  ['clubeMaisRecorrente', 'Clube mais recorrente'],
  ['contagemDeClubesNoPeriodo', 'Contagem de clubes'],
  ['contagemPorFuncao', 'Contagem por função'],
] as const
export type Operacao = (typeof operacoes)[number][0]
export interface ResultadoConsulta {
  contagem?: boolean
  titulo: string
  linhas: { rotulo: string; valor: string }[]
}
export function useConsultas() {
  const resultado = ref<ResultadoConsulta | null>(null)
  const erro = ref(''),
    vazio = ref(false),
    carregando = ref(false)
  let controller: AbortController | undefined
  function limpar() {
    controller?.abort()
    controller = undefined
    resultado.value = null
    erro.value = ''
    vazio.value = false
    carregando.value = false
  }
  onUnmounted(limpar)
  async function consultar(operacao: Operacao, data: string, periodo: Periodo) {
    limpar()
    if (operacao === 'timeDaData' && !data) {
      erro.value = 'Informe a data da escalação.'
      return
    }
    if (
      operacao !== 'timeDaData' &&
      periodo.dataInicial &&
      periodo.dataFinal &&
      periodo.dataInicial > periodo.dataFinal
    ) {
      erro.value = 'A data inicial não pode ser posterior à final.'
      return
    }
    const atual = new AbortController()
    controller = atual
    carregando.value = true
    const signal = atual.signal
    try {
      let linhas: ResultadoConsulta['linhas'] = []
      switch (operacao) {
        case 'timeDaData': {
          const t = await consultaService.timeDaData(data, signal)
          linhas = [
            { rotulo: 'Clube', valor: t.clube },
            { rotulo: 'Data', valor: t.data.split('-').reverse().join('/') },
            ...t.integrantes.map((i) => ({
              rotulo: `Integrante #${i.id}`,
              valor: `${i.nome} — ${i.funcao}`,
            })),
          ]
          break
        }
        case 'integranteMaisUsado': {
          const i = await consultaService.integranteMaisUsado(periodo, signal)
          linhas = [
            { rotulo: 'Nome', valor: i.nome },
            { rotulo: 'Função', valor: i.funcao },
            { rotulo: 'ID', valor: String(i.id) },
          ]
          break
        }
        case 'integrantesDoTimeMaisRecorrente':
          linhas = (await consultaService.integrantesDoTimeMaisRecorrente(periodo, signal)).map(
            (nome, i) => ({ rotulo: `Integrante ${i + 1}`, valor: nome }),
          )
          break
        case 'funcaoMaisRecorrente':
          linhas = [
            {
              rotulo: 'Função',
              valor: (await consultaService.funcaoMaisRecorrente(periodo, signal))['Função'],
            },
          ]
          break
        case 'clubeMaisRecorrente':
          linhas = [
            {
              rotulo: 'Clube',
              valor: (await consultaService.clubeMaisRecorrente(periodo, signal)).clube,
            },
          ]
          break
        case 'contagemDeClubesNoPeriodo':
        case 'contagemPorFuncao':
          linhas = Object.entries(await consultaService[operacao](periodo, signal)).map(
            ([rotulo, valor]) => ({ rotulo, valor: String(valor) }),
          )
          break
      }
      if (controller !== atual) return
      vazio.value = linhas.length === 0
      if (!vazio.value)
        resultado.value = {
          titulo: operacoes.find((o) => o[0] === operacao)?.[1] ?? operacao,
          contagem: operacao === 'contagemDeClubesNoPeriodo' || operacao === 'contagemPorFuncao',
          linhas,
        }
    } catch (e) {
      if (controller !== atual) return
      if (e instanceof ErroApi && e.status === 404) vazio.value = true
      else erro.value = e instanceof Error ? e.message : 'Não foi possível consultar.'
    } finally {
      if (controller === atual) carregando.value = false
    }
  }
  return { resultado, erro, vazio, carregando, consultar, limpar }
}
