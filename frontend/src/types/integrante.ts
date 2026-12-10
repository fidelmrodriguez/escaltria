export interface IntegranteRequest {
  nome: string
  funcao: string
}

export interface Integrante extends IntegranteRequest {
  id: number
}
