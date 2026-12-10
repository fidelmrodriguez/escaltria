import type { Integrante } from './integrante'

export interface EscalacaoRequest {
  clube: string
  data: string
  idsIntegrantes: number[]
}

export interface TimeConsulta {
  clube: string
  data: string
  integrantes: Integrante[]
}

export interface Escalacao extends TimeConsulta {
  id: number
}
