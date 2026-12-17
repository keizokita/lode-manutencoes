<script setup lang="ts">
defineProps<{ tamanho: number }>()
</script>

<template>
  <span class="indicador" role="status">
    <svg :width="tamanho" :height="tamanho" viewBox="0 0 32 32" aria-hidden="true">
      <circle cx="16" cy="16" r="14" />
    </svg>
    <span class="texto">Carregando…</span>
  </span>
</template>

<style scoped>
.indicador {
  display: inline-flex;
  align-items: center;
  gap: var(--espaco-2);
}

svg {
  animation: girar 1s linear infinite;
}

/* Arco de 3/4 de volta: a circunferência mede 88 (RF-28) */
circle {
  fill: none;
  stroke: var(--cor-secundaria);
  stroke-width: 4;
  stroke-dasharray: 66 22;
  stroke-linecap: round;
}

/* Com animação, o texto fica só para leitores de tela */
.texto {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip-path: inset(50%);
  white-space: nowrap;
}

@keyframes girar {
  to {
    transform: rotate(360deg);
  }
}

@media (prefers-reduced-motion: reduce) {
  svg {
    animation: none;
  }

  .texto {
    position: static;
    width: auto;
    height: auto;
    clip-path: none;
  }
}
</style>
