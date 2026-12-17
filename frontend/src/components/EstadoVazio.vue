<script setup lang="ts">
import { vSurgir } from '@/utils/surgir'

defineProps<{ mensagem: string }>()
</script>

<template>
  <div v-surgir class="vazio">
    <p class="palavra" aria-hidden="true">opa<span class="exclamacao">!</span></p>
    <p>{{ mensagem }}</p>
    <slot />
  </div>
</template>

<style scoped>
.vazio {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--espaco-4);
  padding: var(--espaco-6) var(--espaco-4);
  text-align: center;
  overflow-wrap: anywhere;
}

.palavra {
  color: var(--cor-primaria);
  font: 700 64px/1 var(--fonte-titulo);
}

.exclamacao {
  color: var(--cor-acento);
}
</style>
