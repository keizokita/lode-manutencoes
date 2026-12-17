<script setup lang="ts">
import { CORES_STATUS, ROTULOS_STATUS } from '@/constants/rotulos'
import type { Status } from '@/types/equipamento'

const status = defineModel<Status | undefined>({ required: true })
</script>

<template>
  <select v-model="status" class="campo filtro" aria-label="Filtrar por status">
    <option :value="undefined">Todos os status</option>
    <option
      v-for="(rotulo, codigo) in ROTULOS_STATUS"
      :key="codigo"
      :value="codigo"
      class="opcao-status"
      :style="{ '--cor-do-status': CORES_STATUS[codigo].faixa }"
    >
      {{ rotulo }}
    </option>
  </select>
</template>

<style scoped>
.filtro {
  flex: 0 1 240px;
}
</style>
