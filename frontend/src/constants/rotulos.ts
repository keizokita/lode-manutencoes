import type { Status, Tipo } from '@/types/equipamento'

export const ROTULOS_TIPO: Record<Tipo, string> = {
  BOMBA: 'Bomba',
  PAINEL: 'Painel',
  TUBULACAO: 'Tubulação',
  RESERVATORIO: 'Reservatório',
  VALVULA: 'Válvula',
  FILTRO: 'Filtro',
  HIDROMETRO: 'Hidrômetro',
  SENSOR_NIVEL: 'Sensor de Nível',
}

export const ROTULOS_STATUS: Record<Status, string> = {
  OPERACIONAL: 'Operacional',
  MANUTENCAO_NECESSARIA: 'Manutenção Necessária',
  CRITICO: 'Crítico',
}

interface CoresStatus {
  /** Faixa lateral do card */
  faixa: string
  /** Fundo do selo */
  fundo: string
  /** Texto do selo */
  texto: string
}

export const CORES_STATUS: Record<Status, CoresStatus> = {
  OPERACIONAL: {
    faixa: 'var(--status-operacional)',
    fundo: 'var(--status-operacional-fundo)',
    texto: 'var(--status-operacional)',
  },
  MANUTENCAO_NECESSARIA: {
    faixa: 'var(--status-manutencao)',
    fundo: 'var(--status-manutencao-fundo)',
    texto: 'var(--status-manutencao-texto)',
  },
  CRITICO: {
    faixa: 'var(--status-critico)',
    fundo: 'var(--status-critico-fundo)',
    texto: 'var(--status-critico)',
  },
}
