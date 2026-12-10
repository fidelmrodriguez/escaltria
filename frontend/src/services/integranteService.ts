import { requisitar } from './api'
import type { Integrante, IntegranteRequest } from '../types/integrante'

export const integranteService = {
  listar: (signal?: AbortSignal) => requisitar<Integrante[]>('/integrantes', { signal }),
  buscar: (id: number, signal?: AbortSignal) =>
    requisitar<Integrante>(`/integrantes/${id}`, { signal }),
  cadastrar: (dados: IntegranteRequest) =>
    requisitar<Integrante>('/integrantes', {
      method: 'POST',
      body: JSON.stringify(dados),
    }),
}
