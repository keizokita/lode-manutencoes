<script setup lang="ts">
const ativo = defineModel<boolean>({ required: true })

const opcoes = [
  { rotulo: 'Ativos', valor: true },
  { rotulo: 'Desativados', valor: false },
]
</script>

<template>
  <div class="seletor" role="group" aria-label="Situação">
    <button
      v-for="{ rotulo, valor } in opcoes"
      :key="rotulo"
      type="button"
      class="botao"
      :class="{ 'botao--secundario': ativo !== valor }"
      :aria-pressed="ativo === valor"
      @click="ativo = valor"
    >
      {{ rotulo }}
    </button>
  </div>
</template>

<style scoped>
.seletor {
  display: flex;
}

/* Os dois botões são colados, então não se deslocam */
.seletor .botao:hover:enabled {
  box-shadow: none;
  translate: 0;
}

.botao:first-child {
  border-top-right-radius: 0;
  border-bottom-right-radius: 0;
}

.botao:last-child {
  border-top-left-radius: 0;
  border-bottom-left-radius: 0;
}

.botao:focus-visible {
  position: relative;
}
</style>
