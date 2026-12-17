import { onMounted, ref, watch } from 'vue'

import * as api from '@/services/api'
import type { DadosEquipamento, Equipamento, Status } from '@/types/equipamento'
import { gravarFiltrosNaUrl, lerFiltrosDaUrl } from '@/utils/urlFiltros'

export interface Aviso {
  tipo: 'sucesso' | 'erro'
  texto: string
}

const PAUSA_DE_DIGITACAO = 300

/** Concentra a lista, o carregamento, os erros, os filtros e as operações (ADR-0011). */
export function useEquipamentos() {
  const equipamentos = ref<Equipamento[]>([])
  /** Primeira carga: a tela mostra só o indicador. */
  const carregando = ref(true)
  /** Buscas seguintes: a lista atual continua visível. */
  const buscando = ref(false)
  const erroAoCarregar = ref(false)

  const aviso = ref<Aviso | null>(null)

  const iniciais = lerFiltrosDaUrl()
  const ativo = ref(iniciais.ativo)
  const nome = ref(iniciais.nome)
  const status = ref(iniciais.status)
  /** Filtros da lista que está na tela, que pode estar atrás do que está sendo digitado. */
  const filtrosAplicados = ref(iniciais)

  let requisicao: AbortController | undefined
  let pausa: ReturnType<typeof setTimeout> | undefined

  /** Cada busca cancela a anterior, para uma resposta atrasada nunca sobrescrever a mais nova (ADR-0010). */
  async function buscar() {
    clearTimeout(pausa)
    requisicao?.abort()
    const atual = (requisicao = new AbortController())
    const filtros = { ativo: ativo.value, nome: nome.value.trim(), status: status.value }
    gravarFiltrosNaUrl(filtros)
    buscando.value = true
    try {
      equipamentos.value = await api.listar(filtros, atual.signal)
      filtrosAplicados.value = filtros
      erroAoCarregar.value = false
    } catch {
      if (!atual.signal.aborted) erroAoCarregar.value = true
    } finally {
      if (requisicao === atual) {
        buscando.value = false
        carregando.value = false
      }
    }
  }

  function carregar() {
    carregando.value = true
    return buscar()
  }

  watch(nome, () => {
    clearTimeout(pausa)
    pausa = setTimeout(buscar, PAUSA_DE_DIGITACAO)
  })

  watch([ativo, status], buscar)

  /** Executa a operação na API, avisa o usuário e atualiza a lista sem recarregar a página. */
  async function executar(operacao: Promise<unknown>, sucesso: string) {
    await operacao
    aviso.value = { tipo: 'sucesso', texto: sucesso }
    void buscar()
  }

  // O formulário mostra os próprios erros, então cadastrar e editar deixam o erro passar.
  const cadastrar = (dados: DadosEquipamento) =>
    executar(api.cadastrar(dados), 'Equipamento cadastrado')

  const editar = (id: number, dados: DadosEquipamento) =>
    executar(api.editar(id, dados), 'Equipamento atualizado')

  // As ações do card não têm onde mostrar o erro, então ele vira um aviso.
  async function executarNoCard(operacao: Promise<unknown>, sucesso: string) {
    try {
      await executar(operacao, sucesso)
    } catch (erro) {
      aviso.value = { tipo: 'erro', texto: (erro as Error).message }
    }
  }

  const alterarStatus = (id: number, status: Status) =>
    executarNoCard(api.alterarStatus(id, status), 'Status alterado')

  const desativar = (id: number) => executarNoCard(api.desativar(id), 'Equipamento desativado')

  const reativar = (id: number) => executarNoCard(api.reativar(id), 'Equipamento reativado')

  onMounted(carregar)

  return {
    equipamentos,
    carregando,
    buscando,
    erroAoCarregar,
    aviso,
    ativo,
    nome,
    status,
    filtrosAplicados,
    carregar,
    cadastrar,
    editar,
    alterarStatus,
    desativar,
    reativar,
  }
}
