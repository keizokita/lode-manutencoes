// Espelha a SPEC-02.
export type Tipo = 'BOMBA' | 'PAINEL' | 'TUBULACAO'

export type Status = 'OPERACIONAL' | 'MANUTENCAO_NECESSARIA' | 'CRITICO'

export interface Equipamento {
  id: number
  nome: string
  tipo: Tipo
  /** AAAA-MM-DD */
  dataInstalacao: string
  status: Status
  ativo: boolean
}

export interface ErroResponse {
  status: number
  erro: string
  mensagem: string
  campos?: { campo: string; mensagem: string }[]
}
