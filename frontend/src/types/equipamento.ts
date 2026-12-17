// Espelha a SPEC-02.
export type Tipo =
  | 'BOMBA'
  | 'PAINEL'
  | 'TUBULACAO'
  | 'RESERVATORIO'
  | 'VALVULA'
  | 'FILTRO'
  | 'HIDROMETRO'
  | 'SENSOR_NIVEL'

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

/** O que o formulário envia. Campos vazios vão como null e a API aponta cada erro. */
export interface DadosEquipamento {
  nome: string
  tipo: Tipo | null
  dataInstalacao: string | null
  /** Só no cadastro (RN-08) */
  status?: Status
}

export interface ErroResponse {
  status: number
  erro: string
  mensagem: string
  campos?: { campo: string; mensagem: string }[]
}
