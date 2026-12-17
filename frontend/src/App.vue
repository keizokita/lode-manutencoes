<script setup lang="ts">
import Cabecalho from '@/components/Cabecalho.vue'
import EquipamentoCard from '@/components/EquipamentoCard.vue'
import EstadoVazio from '@/components/EstadoVazio.vue'
import IndicadorCarregamento from '@/components/IndicadorCarregamento.vue'
import { useEquipamentos } from '@/composables/useEquipamentos'

const { equipamentos, carregando, erroAoCarregar, carregar } = useEquipamentos()
</script>

<template>
  <Cabecalho />

  <main class="area">
    <h1 class="titulo">equipamentos</h1>

    <div v-if="carregando" class="centro">
      <IndicadorCarregamento :tamanho="32" />
    </div>

    <div v-else-if="erroAoCarregar" class="centro" role="alert">
      <p>Não foi possível carregar os equipamentos</p>
      <button type="button" class="botao" @click="carregar">Tentar novamente</button>
    </div>

    <EstadoVazio v-else-if="equipamentos.length === 0" mensagem="Nenhum equipamento cadastrado" />

    <ul v-else class="lista">
      <li v-for="equipamento in equipamentos" :key="equipamento.id">
        <EquipamentoCard :equipamento="equipamento" />
      </li>
    </ul>
  </main>
</template>

<style scoped>
.area {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--espaco-6) var(--espaco-5);
}

.titulo {
  margin-bottom: var(--espaco-5);
  color: var(--cor-primaria);
  font: 700 32px/1.2 var(--fonte-titulo);
}

.centro {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--espaco-4);
  padding: var(--espaco-6) var(--espaco-4);
  text-align: center;
}

.lista {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(min(100%, 280px), 1fr));
  gap: var(--espaco-4);
  margin: 0;
  padding: 0;
  list-style: none;
}
</style>
