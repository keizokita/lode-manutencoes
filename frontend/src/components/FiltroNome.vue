<script setup lang="ts">
import { faMagnifyingGlass } from '@fortawesome/free-solid-svg-icons'
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'

import IndicadorCarregamento from '@/components/IndicadorCarregamento.vue'

defineProps<{ buscando: boolean }>()
const nome = defineModel<string>({ required: true })
</script>

<template>
  <div class="filtro">
    <FontAwesomeIcon :icon="faMagnifyingGlass" class="lupa" />
    <input
      v-model="nome"
      type="search"
      class="campo"
      placeholder="Buscar por nome"
      aria-label="Buscar por nome"
    />
    <IndicadorCarregamento v-if="buscando" :tamanho="16" class="indicador" />
  </div>
</template>

<style scoped>
.filtro {
  position: relative;
  flex: 1 1 240px;
  max-width: 420px;
}

.campo {
  padding-left: 36px;
  padding-right: 36px;
}

.campo::-webkit-search-cancel-button {
  display: none;
}

.lupa,
.indicador {
  position: absolute;
  top: 50%;
  translate: 0 -50%;
  pointer-events: none;
}

.lupa {
  left: var(--espaco-3);
  color: var(--cor-texto-suave);
}

.indicador {
  right: var(--espaco-3);
}
</style>
