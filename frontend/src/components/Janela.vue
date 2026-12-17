<script setup lang="ts">
import { onMounted, useTemplateRef } from 'vue'

defineProps<{ titulo: string }>()
const emit = defineEmits<{ fechar: [] }>()

// <dialog> nativo: prende o foco, fecha com Esc e devolve o foco a quem abriu.
const janela = useTemplateRef('janela')
const fechar = () => janela.value?.close()

// Só avisa que fechou depois da animação de saída; antes disso, a janela sumiria de repente.
async function aoFechar() {
  const animacoes = janela.value?.getAnimations({ subtree: true }) ?? []
  await Promise.allSettled(animacoes.map((animacao) => animacao.finished))
  emit('fechar')
}

onMounted(() => janela.value?.showModal())
defineExpose({ fechar })
</script>

<template>
  <dialog ref="janela" class="janela" aria-labelledby="titulo-janela" @close="aoFechar">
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

.janela,
.janela::backdrop {
  opacity: 0;
  transition: var(--duracao-media) var(--curva);
  transition-property: opacity, translate, scale, display, overlay;
  transition-behavior: allow-discrete;
}

.janela {
  translate: 0 24px;
  scale: 0.97;
}

.janela::backdrop {
  background: var(--cor-texto);
}

.janela[open] {
  opacity: 1;
  translate: 0;
  scale: 1;
}

.janela[open]::backdrop {
  opacity: 0.5;
}

@starting-style {
  .janela[open] {
    opacity: 0;
    translate: 0 24px;
    scale: 0.97;
  }

  .janela[open]::backdrop {
    opacity: 0;
  }
}

.titulo {
  margin-bottom: var(--espaco-4);
  font: 700 20px/1.3 var(--fonte-titulo);
}
</style>
