import { ROTULOS_STATUS } from '@/constants/rotulos'
import type { Filtros } from '@/services/api'
import type { Status } from '@/types/equipamento'

/** Lê os filtros do endereço, ex.: ?ativo=false&nome=bom&status=CRITICO (RF-21). */
export function lerFiltrosDaUrl(): Filtros {
  const parametros = new URLSearchParams(location.search)
  const status = parametros.get('status') ?? ''
  return {
    ativo: parametros.get('ativo') !== 'false',
    nome: parametros.get('nome') ?? '',
    status: status in ROTULOS_STATUS ? (status as Status) : undefined,
  }
}

/** Grava no endereço só o que foge do padrão, sem criar entradas no histórico do navegador. */
export function gravarFiltrosNaUrl({ ativo, nome, status }: Filtros) {
  const parametros = new URLSearchParams()
  if (!ativo) parametros.set('ativo', 'false')
  if (nome) parametros.set('nome', nome)
  if (status) parametros.set('status', status)
  const busca = parametros.toString()
  history.replaceState(null, '', busca ? `?${busca}` : location.pathname)
}
