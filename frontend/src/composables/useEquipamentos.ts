import { onMounted, ref, watch } from 'vue'

import * as api from '@/services/api'
import type { Equipamento } from '@/types/equipamento'

const PAUSA_DE_DIGITACAO = 300

/** Concentra a lista, o carregamento, os erros, os filtros e as operações (ADR-0011). */
export function useEquipamentos() {
  const equipamentos = ref<Equipamento[]>([])
  /** Primeira carga: a tela mostra só o indicador. */
  const carregando = ref(true)
  /** Buscas seguintes: a lista atual continua visível. */
  const buscando = ref(false)
  const erroAoCarregar = ref(false)

  const nome = ref('')
  /** Termo da lista que está na tela, que pode estar atrás do que está sendo digitado. */
  const nomeAplicado = ref('')

  let requisicao: AbortController | undefined
  let pausa: ReturnType<typeof setTimeout> | undefined

  /** Cada busca cancela a anterior, para uma resposta atrasada nunca sobrescrever a mais nova (ADR-0010). */
  async function buscar() {
    clearTimeout(pausa)
    requisicao?.abort()
    const atual = (requisicao = new AbortController())
    const termo = nome.value.trim()
    buscando.value = true
    try {
      equipamentos.value = await api.listar(termo, atual.signal)
      nomeAplicado.value = termo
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

  onMounted(carregar)

  return { equipamentos, carregando, buscando, erroAoCarregar, nome, nomeAplicado, carregar }
}
