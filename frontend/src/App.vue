<script setup lang="ts">
import { faPlus } from '@fortawesome/free-solid-svg-icons'
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'
import { computed, ref } from 'vue'

import Cabecalho from '@/components/Cabecalho.vue'
import ConfirmacaoDialog from '@/components/ConfirmacaoDialog.vue'
import EquipamentoCard from '@/components/EquipamentoCard.vue'
import EquipamentoForm from '@/components/EquipamentoForm.vue'
import EstadoVazio from '@/components/EstadoVazio.vue'
import FiltroNome from '@/components/FiltroNome.vue'
import FiltroStatus from '@/components/FiltroStatus.vue'
import IndicadorCarregamento from '@/components/IndicadorCarregamento.vue'
import Mensagem from '@/components/Mensagem.vue'
import SeletorSituacao from '@/components/SeletorSituacao.vue'
import { ROTULOS_STATUS } from '@/constants/rotulos'
import { useEquipamentos } from '@/composables/useEquipamentos'
import type { Equipamento } from '@/types/equipamento'
import { vSurgir } from '@/utils/surgir'

const {
  equipamentos,
  carregando,
  buscando,
  erroAoCarregar,
  aviso,
  ativo,
  nome,
  status,
  filtrosAplicados,
  carregar,
  cadastrar,
  editar,
  alterarStatus,
  desativar,
  reativar,
} = useEquipamentos()

/** Ex.: "'bomba' e 'Crítico'"; vazio quando não há filtro de nome nem de status. */
const termoAplicado = computed(() => {
  const { nome, status } = filtrosAplicados.value
  return [nome, status && ROTULOS_STATUS[status]]
    .filter(Boolean)
    .map((termo) => `'${termo}'`)
    .join(' e ')
})

const cadastrando = ref(false)
const emEdicao = ref<Equipamento | null>(null)
const emExclusao = ref<Equipamento | null>(null)
</script>

<template>
  <Cabecalho>
    <button type="button" class="botao botao--cabecalho" @click="cadastrando = true">
      <FontAwesomeIcon :icon="faPlus" /> Novo equipamento
    </button>
  </Cabecalho>

  <main class="area">
    <h1 class="titulo">Equipamentos</h1>

    <div class="filtros">
      <FiltroNome v-model="nome" :buscando="buscando && !carregando" />
      <FiltroStatus v-model="status" />
      <SeletorSituacao v-model="ativo" />
    </div>

    <div v-if="carregando" class="centro">
      <IndicadorCarregamento :tamanho="32" />
    </div>

    <div v-else-if="erroAoCarregar" class="centro" role="alert">
      <p>Não foi possível carregar os equipamentos</p>
      <button type="button" class="botao" @click="carregar">Tentar novamente</button>
    </div>

    <EstadoVazio
      v-else-if="equipamentos.length === 0 && termoAplicado"
      :mensagem="`Nenhum equipamento encontrado para ${termoAplicado}`"
    />

    <EstadoVazio
      v-else-if="equipamentos.length === 0 && !filtrosAplicados.ativo"
      mensagem="Nenhum equipamento desativado"
    />

    <EstadoVazio v-else-if="equipamentos.length === 0" mensagem="Nenhum equipamento cadastrado">
      <button type="button" class="botao" @click="cadastrando = true">Cadastrar equipamento</button>
    </EstadoVazio>

    <!-- A chave muda a cada filtro aplicado: os cards são recriados e surgem de novo (RF-34) -->
    <ul v-else :key="JSON.stringify(filtrosAplicados)" class="lista">
      <li v-for="equipamento in equipamentos" :key="equipamento.id" v-surgir>
        <EquipamentoCard
          :equipamento="equipamento"
          @editar="emEdicao = equipamento"
          @excluir="emExclusao = equipamento"
          @reativar="reativar(equipamento.id)"
          @alterar-status="(status) => alterarStatus(equipamento.id, status)"
        />
      </li>
    </ul>
  </main>

  <EquipamentoForm v-if="cadastrando" :salvar="cadastrar" @fechar="cadastrando = false" />
  <EquipamentoForm
    v-if="emEdicao"
    :equipamento="emEdicao"
    :salvar="(dados) => editar(emEdicao!.id, dados)"
    @fechar="emEdicao = null"
  />
  <ConfirmacaoDialog
    v-if="emExclusao"
    :titulo="emExclusao.nome"
    texto="Desativar este equipamento? Ele sairá da lista de ativos e poderá ser reativado depois."
    acao="Excluir"
    @confirmar="desativar(emExclusao.id)"
    @fechar="emExclusao = null"
  />
  <Mensagem v-model="aviso" />
</template>

<style scoped>
.botao--cabecalho,
.botao--cabecalho:hover {
  border-color: var(--cor-secundaria);
  background: transparent;
}

.botao--cabecalho:hover {
  background: var(--cor-secundaria);
  color: var(--cor-primaria);
}

.botao--cabecalho:focus-visible {
  outline-color: var(--cor-superficie);
}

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

.filtros {
  display: flex;
  flex-wrap: wrap;
  gap: var(--espaco-3);
  margin-bottom: var(--espaco-5);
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
  gap: var(--espaco-6);
  margin: 0;
  padding: 0;
  list-style: none;
}
</style>
