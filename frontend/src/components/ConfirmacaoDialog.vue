<script setup lang="ts">
import Janela from '@/components/Janela.vue'

defineProps<{ titulo: string; texto: string; acao: string }>()
const emit = defineEmits<{ confirmar: []; fechar: [] }>()
</script>

<template>
  <Janela v-slot="{ fechar }" :titulo="titulo" @fechar="emit('fechar')">
    <p>{{ texto }}</p>
    <div class="acoes">
      <button type="button" class="botao botao--secundario" @click="fechar">Cancelar</button>
      <button type="button" class="botao botao--perigo-cheio" @click="(emit('confirmar'), fechar())">
        {{ acao }}
      </button>
    </div>
  </Janela>
</template>

<style scoped>
.acoes {
  display: flex;
  justify-content: flex-end;
  gap: var(--espaco-2);
  margin-top: var(--espaco-5);
}
</style>
