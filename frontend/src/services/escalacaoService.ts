import { requisitar } from './api'
import type { Escalacao, EscalacaoRequest } from '../types/escalacao'

export const escalacaoService = {
  listar: (signal?: AbortSignal) => requisitar<Escalacao[]>('/times', { signal }),
  buscar: (id: number, signal?: AbortSignal) => requisitar<Escalacao>(`/times/${id}`, { signal }),
  cadastrar: (dados: EscalacaoRequest) =>
    requisitar<Escalacao>('/times', {
      method: 'POST',
      body: JSON.stringify(dados),
    }),
}
