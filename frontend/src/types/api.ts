export interface ProblemaApi {
  type?: string
  title?: string
  status?: number
  detail?: string
  instance?: string
  codigo?: string
  campos?: Record<string, string>
  ids?: number[]
}
