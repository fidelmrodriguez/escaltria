import { requisitar } from './api'
import type { Periodo, Contagem, FuncaoRecorrente, ClubeRecorrente } from '../types/consulta'
import type { Integrante } from '../types/integrante'
import type { TimeConsulta } from '../types/escalacao'

function consultar<T>(rota: string, periodo: Periodo, signal?: AbortSignal) {
  const params = new URLSearchParams()
  if (periodo.dataInicial) params.set('dataInicial', periodo.dataInicial)
  if (periodo.dataFinal) params.set('dataFinal', periodo.dataFinal)
  const query = params.toString()
  return requisitar<T>(`/consultas/${rota}${query ? `?${query}` : ''}`, { signal })
}

export const consultaService = {
  timeDaData: (data: string, signal?: AbortSignal) =>
    requisitar<TimeConsulta>(`/consultas/time-da-data?${new URLSearchParams({ data })}`, {
      signal,
    }),
  integranteMaisUsado: (periodo: Periodo = {}, signal?: AbortSignal) =>
    consultar<Integrante>('integrante-mais-usado', periodo, signal),
  integrantesDoTimeMaisRecorrente: (periodo: Periodo = {}, signal?: AbortSignal) =>
    consultar<string[]>('integrantes-do-time-mais-recorrente', periodo, signal),
  funcaoMaisRecorrente: (periodo: Periodo = {}, signal?: AbortSignal) =>
    consultar<FuncaoRecorrente>('funcao-mais-recorrente', periodo, signal),
  clubeMaisRecorrente: (periodo: Periodo = {}, signal?: AbortSignal) =>
    consultar<ClubeRecorrente>('clube-mais-recorrente', periodo, signal),
  contagemDeClubesNoPeriodo: (periodo: Periodo = {}, signal?: AbortSignal) =>
    consultar<Contagem>('contagem-de-clubes', periodo, signal),
  contagemPorFuncao: (periodo: Periodo = {}, signal?: AbortSignal) =>
    consultar<Contagem>('contagem-por-funcao', periodo, signal),
}
