<script setup lang="ts">
// O logotipo só aparece se o arquivo oficial estiver na pasta; nunca é substituído por um desenho (RF-32).
const arquivos = import.meta.glob<string>('../assets/marca/logo-lode-fundo-roxo.png', {
  eager: true,
  import: 'default',
})
const logotipo = Object.values(arquivos)[0]
</script>

<template>
  <header class="cabecalho">
    <svg class="arcos" viewBox="0 0 160 88" aria-hidden="true">
      <circle class="arco" cx="130" cy="64" r="44" />
      <circle class="arco arco--acento" cx="130" cy="64" r="56" />
      <circle class="arco" cx="130" cy="64" r="68" />
    </svg>
    <div class="marca">
      <template v-if="logotipo">
        <img :src="logotipo" alt="LODE — We Love Code" class="logotipo" />
        <span class="divisor" aria-hidden="true"></span>
      </template>
      <span class="nome">manutenções</span>
    </div>
    <slot />
  </header>
</template>

<style scoped>
.cabecalho {
  position: relative;
  overflow: hidden;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: var(--espaco-3);
  min-height: 88px;
  padding: var(--espaco-4) var(--espaco-5);
  background: var(--cor-primaria);
  color: var(--cor-superficie);
}

.cabecalho > :not(.arcos) {
  position: relative;
}

.marca {
  display: flex;
  align-items: center;
  gap: var(--espaco-4);
}

.logotipo {
  height: 56px;
  width: auto;
}

.divisor {
  width: 1px;
  height: 40px;
  background: var(--cor-superficie);
  opacity: 0.4;
}

.nome {
  font: 600 20px/1.2 var(--fonte-titulo);
}

.arcos {
  position: absolute;
  top: 0;
  right: 0;
  height: 100%;
  opacity: 0.35;
}

.arco {
  fill: none;
  stroke: var(--cor-secundaria);
  stroke-width: 2;
}

.arco--acento {
  stroke: var(--cor-acento);
}
</style>
