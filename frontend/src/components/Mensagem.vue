<script setup lang="ts">
import { faXmark } from '@fortawesome/free-solid-svg-icons'
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'
import { watch } from 'vue'

import type { Aviso } from '@/composables/useEquipamentos'

const aviso = defineModel<Aviso | null>({ required: true })

// O sucesso some sozinho; o erro fica até a pessoa fechar.
watch(aviso, (novo, _anterior, aoTrocar) => {
  if (novo?.tipo !== 'sucesso') return
  const espera = setTimeout(() => (aviso.value = null), 4000)
  aoTrocar(() => clearTimeout(espera))
})
</script>

<template>
  <div class="regiao" aria-live="polite">
    <div v-if="aviso" class="mensagem" :class="`mensagem--${aviso.tipo}`">
      <p>{{ aviso.texto }}</p>
      <button type="button" class="fechar" aria-label="Fechar mensagem" @click="aviso = null">
        <FontAwesomeIcon :icon="faXmark" />
      </button>
    </div>
  </div>
</template>

<style scoped>
.regiao {
  position: fixed;
  right: var(--espaco-4);
  bottom: var(--espaco-4);
  left: var(--espaco-4);
  z-index: 1;
  display: flex;
  justify-content: flex-end;
  pointer-events: none;
}

.mensagem {
  display: flex;
  align-items: center;
  gap: var(--espaco-3);
  padding: var(--espaco-3) var(--espaco-4);
  border-left: 4px solid;
  border-radius: var(--raio-botao);
  box-shadow: var(--sombra-card);
  pointer-events: auto;
}

.mensagem--sucesso {
  background: var(--status-operacional-fundo);
  color: var(--status-operacional);
}

.mensagem--erro {
  background: var(--status-critico-fundo);
  color: var(--status-critico);
}

.fechar {
  padding: var(--espaco-1) var(--espaco-2);
  border: 0;
  background: none;
  color: inherit;
  cursor: pointer;
}
</style>
