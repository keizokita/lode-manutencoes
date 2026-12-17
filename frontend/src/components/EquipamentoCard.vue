<script setup lang="ts">
import { faPen } from '@fortawesome/free-solid-svg-icons'
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'
import { computed } from 'vue'

import { CORES_STATUS, ROTULOS_STATUS, ROTULOS_TIPO } from '@/constants/rotulos'
import type { Equipamento } from '@/types/equipamento'
import { formatarData } from '@/utils/formatarData'

const props = defineProps<{ equipamento: Equipamento }>()
const emit = defineEmits<{ editar: [] }>()

const cores = computed(() => CORES_STATUS[props.equipamento.status])
</script>

<template>
  <article class="card">
    <h2 class="nome">{{ equipamento.nome }}</h2>
    <p class="detalhe">{{ ROTULOS_TIPO[equipamento.tipo] }}</p>
    <p class="detalhe">Instalado em {{ formatarData(equipamento.dataInstalacao) }}</p>
    <p>
      <span class="selo">{{ ROTULOS_STATUS[equipamento.status] }}</span>
    </p>
    <div class="acoes">
      <button type="button" class="botao botao--secundario" @click="emit('editar')">
        <FontAwesomeIcon :icon="faPen" /> Editar
      </button>
    </div>
  </article>
</template>

<style scoped>
.card {
  display: flex;
  flex-direction: column;
  gap: var(--espaco-2);
  height: 100%;
  padding: var(--espaco-4);
  border-left: 4px solid v-bind('cores.faixa');
  border-radius: var(--raio-card);
  background: var(--cor-superficie);
  box-shadow: var(--sombra-card);
}

.nome {
  font: 600 17px/1.35 var(--fonte-titulo);
  overflow-wrap: anywhere;
}

.detalhe {
  color: var(--cor-texto-suave);
}

.acoes {
  display: flex;
  flex-wrap: wrap;
  gap: var(--espaco-2);
  margin-top: auto;
  padding-top: var(--espaco-2);
}

.selo {
  background: v-bind('cores.fundo');
  color: v-bind('cores.texto');
}
</style>
