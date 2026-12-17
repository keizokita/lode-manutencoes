import type { Status, Tipo } from '@/types/equipamento'

export const ROTULOS_TIPO: Record<Tipo, string> = {
  BOMBA: 'Bomba',
  PAINEL: 'Painel',
  TUBULACAO: 'Tubulação',
}

export const ROTULOS_STATUS: Record<Status, string> = {
  OPERACIONAL: 'Operacional',
  MANUTENCAO_NECESSARIA: 'Manutenção Necessária',
  CRITICO: 'Crítico',
}
