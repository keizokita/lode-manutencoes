<script setup lang="ts">
import { ROTULOS_STATUS, ROTULOS_TIPO } from '@/constants/rotulos'
import type { Equipamento } from '@/types/equipamento'
import { formatarData } from '@/utils/formatarData'

defineProps<{ equipamento: Equipamento }>()
</script>

<template>
  <article class="card">
    <h2 class="nome">{{ equipamento.nome }}</h2>
    <p class="detalhe">{{ ROTULOS_TIPO[equipamento.tipo] }}</p>
    <p class="detalhe">Instalado em {{ formatarData(equipamento.dataInstalacao) }}</p>
    <p>
      <span class="selo">{{ ROTULOS_STATUS[equipamento.status] }}</span>
    </p>
  </article>
</template>

<style scoped>
.card {
  display: flex;
  flex-direction: column;
  gap: var(--espaco-2);
  height: 100%;
  padding: var(--espaco-4);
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

.selo {
  margin-left: calc(-1 * var(--espaco-1));
}
</style>
