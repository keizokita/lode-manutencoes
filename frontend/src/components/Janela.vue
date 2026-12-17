<script setup lang="ts">
import { onMounted, useTemplateRef } from 'vue'

defineProps<{ titulo: string }>()
const emit = defineEmits<{ fechar: [] }>()

// <dialog> nativo: prende o foco, fecha com Esc e devolve o foco a quem abriu.
const janela = useTemplateRef('janela')
const fechar = () => janela.value?.close()

onMounted(() => janela.value?.showModal())
defineExpose({ fechar })
</script>

<template>
  <dialog ref="janela" class="janela" aria-labelledby="titulo-janela" @close="emit('fechar')">
    <h2 id="titulo-janela" class="titulo">{{ titulo }}</h2>
    <slot :fechar="fechar" />
  </dialog>
</template>

<style scoped>
.janela {
  width: min(480px, calc(100vw - 2 * var(--espaco-4)));
  padding: var(--espaco-5);
  border: 0;
  border-radius: var(--raio-card);
  background: var(--cor-superficie);
  color: var(--cor-texto);
}

.janela::backdrop {
  background: var(--cor-texto);
  opacity: 0.5;
}

.titulo {
  margin-bottom: var(--espaco-4);
  font: 700 20px/1.3 var(--fonte-titulo);
}
</style>
