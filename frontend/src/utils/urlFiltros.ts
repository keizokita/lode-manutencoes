import type { Filtros } from '@/services/api'

/** Lê os filtros do endereço, ex.: ?ativo=false&nome=bom (RF-21). */
export function lerFiltrosDaUrl(): Filtros {
  const parametros = new URLSearchParams(location.search)
  return { ativo: parametros.get('ativo') !== 'false', nome: parametros.get('nome') ?? '' }
}

/** Grava no endereço só o que foge do padrão, sem criar entradas no histórico do navegador. */
export function gravarFiltrosNaUrl({ ativo, nome }: Filtros) {
  const parametros = new URLSearchParams()
  if (!ativo) parametros.set('ativo', 'false')
  if (nome) parametros.set('nome', nome)
  const busca = parametros.toString()
  history.replaceState(null, '', busca ? `?${busca}` : location.pathname)
}
