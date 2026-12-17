import { onMounted, ref } from 'vue'

import * as api from '@/services/api'
import type { Equipamento } from '@/types/equipamento'

/** Concentra a lista, o carregamento, os erros, os filtros e as operações (ADR-0011). */
export function useEquipamentos() {
  const equipamentos = ref<Equipamento[]>([])
  const carregando = ref(true)
  const erroAoCarregar = ref(false)

  async function carregar() {
    carregando.value = true
    erroAoCarregar.value = false
    try {
      equipamentos.value = await api.listar()
    } catch {
      erroAoCarregar.value = true
    } finally {
      carregando.value = false
    }
  }

  onMounted(carregar)

  return { equipamentos, carregando, erroAoCarregar, carregar }
}
