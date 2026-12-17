<script setup lang="ts">
import { faPen, faTrash } from '@fortawesome/free-solid-svg-icons'
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'
import { computed } from 'vue'

import { CORES_STATUS, ROTULOS_STATUS, ROTULOS_TIPO } from '@/constants/rotulos'
import type { Equipamento, Status } from '@/types/equipamento'
import { formatarData } from '@/utils/formatarData'

const props = defineProps<{ equipamento: Equipamento }>()
const emit = defineEmits<{ editar: []; excluir: []; alterarStatus: [status: Status] }>()

const cores = computed(() => CORES_STATUS[props.equipamento.status])

const outrosStatus = computed(() =>
  (Object.keys(ROTULOS_STATUS) as Status[]).filter((status) => status !== props.equipamento.status),
)

function escolherStatus(evento: Event) {
  const campo = evento.target as HTMLSelectElement
  emit('alterarStatus', campo.value as Status)
  campo.value = ''
}
</script>

<template>
  <article class="card">
    <h2 class="nome">{{ equipamento.nome }}</h2>
    <p class="detalhe">{{ ROTULOS_TIPO[equipamento.tipo] }}</p>
    <p class="detalhe">Instalado em {{ formatarData(equipamento.dataInstalacao) }}</p>
    <p>
      <span class="selo">{{ ROTULOS_STATUS[equipamento.status] }}</span>
    </p>
    <select
      class="campo"
      :aria-label="`Alterar status de ${equipamento.nome}`"
      @change="escolherStatus"
    >
      <option value="" selected disabled>Alterar status</option>
      <option v-for="status in outrosStatus" :key="status" :value="status">
        {{ ROTULOS_STATUS[status] }}
      </option>
    </select>
    <div class="acoes">
      <button type="button" class="botao botao--secundario" @click="emit('editar')">
        <FontAwesomeIcon :icon="faPen" /> Editar
      </button>
      <button type="button" class="botao botao--perigo" @click="emit('excluir')">
        <FontAwesomeIcon :icon="faTrash" /> Excluir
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

.campo {
  margin-top: auto;
}

.acoes {
  display: flex;
  flex-wrap: wrap;
  gap: var(--espaco-2);
}

.selo {
  background: v-bind('cores.fundo');
  color: v-bind('cores.texto');
}
</style>
