<script setup lang="ts">
import { ROTULOS_STATUS } from '@/constants/rotulos'
import type { Status } from '@/types/equipamento'

const status = defineModel<Status | undefined>({ required: true })
</script>

<template>
  <select v-model="status" class="campo filtro" aria-label="Filtrar por status">
    <option :value="undefined">Todos os status</option>
    <option v-for="(rotulo, codigo) in ROTULOS_STATUS" :key="codigo" :value="codigo">
      {{ rotulo }}
    </option>
  </select>
</template>

<style scoped>
.filtro {
  flex: 0 1 240px;
}
</style>
