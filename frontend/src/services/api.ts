import axios from 'axios'

import type { DadosEquipamento, Equipamento, ErroResponse, Status } from '@/types/equipamento'

const FALHA_DE_CONEXAO = 'Não foi possível concluir a operação. Tente novamente'

/** Erro já pronto para a tela: mensagem geral e, nos 400 de validação, uma mensagem por campo. */
export class ErroApi extends Error {
  constructor(
    mensagem: string,
    readonly status?: number,
    readonly campos: Record<string, string> = {},
  ) {
    super(mensagem)
  }
}

const http = axios.create({ baseURL: '/api/equipamentos' })

http.interceptors.response.use(undefined, (erro) => {
  if (axios.isCancel(erro)) throw erro
  const corpo: Partial<ErroResponse> | undefined = erro.response?.data
  // Sem "erro" no corpo, a resposta não veio da nossa API (ex.: servidor fora do ar)
  if (!corpo?.erro || !corpo.mensagem) throw new ErroApi(FALHA_DE_CONEXAO)
  const campos = (corpo.campos ?? []).map(({ campo, mensagem }) => [campo, mensagem])
  throw new ErroApi(corpo.mensagem, corpo.status, Object.fromEntries(campos))
})

export interface Filtros {
  ativo: boolean
  nome: string
  /** Ausente: todos os status */
  status?: Status
}

export async function listar(filtros: Filtros, signal: AbortSignal): Promise<Equipamento[]> {
  return (await http.get<Equipamento[]>('', { params: filtros, signal })).data
}

export function cadastrar(dados: DadosEquipamento) {
  return http.post('', dados)
}

export function editar(id: number, dados: DadosEquipamento) {
  return http.put(`/${id}`, dados)
}

export function alterarStatus(id: number, status: Status) {
  return http.patch(`/${id}/status`, { status })
}

export function desativar(id: number) {
  return http.delete(`/${id}`)
}

export function reativar(id: number) {
  return http.patch(`/${id}/reativar`)
}
