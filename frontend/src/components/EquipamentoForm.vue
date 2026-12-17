<script setup lang="ts">
import { nextTick, reactive, ref, useTemplateRef } from 'vue'

import Janela from '@/components/Janela.vue'
import { CORES_STATUS, ROTULOS_STATUS, ROTULOS_TIPO } from '@/constants/rotulos'
import { ErroApi } from '@/services/api'
import type { DadosEquipamento, Equipamento } from '@/types/equipamento'

const props = defineProps<{
  /** Ausente no cadastro */
  equipamento?: Equipamento
  salvar: (dados: DadosEquipamento) => Promise<void>
}>()
const emit = defineEmits<{ fechar: [] }>()

const dados = reactive<DadosEquipamento>(
  props.equipamento
    ? {
        nome: props.equipamento.nome,
        tipo: props.equipamento.tipo,
        dataInstalacao: props.equipamento.dataInstalacao,
      }
    : { nome: '', tipo: null, dataInstalacao: null, status: 'OPERACIONAL' },
)

const janela = useTemplateRef('janela')
const formulario = useTemplateRef('formulario')
const salvando = ref(false)
const erroGeral = ref('')
const erros = ref<Record<string, string>>({})

// As regras ficam só no servidor (P-04); aqui os erros dele são mostrados junto a cada campo.
async function enviar() {
  salvando.value = true
  erroGeral.value = ''
  erros.value = {}
  try {
    await props.salvar({ ...dados, dataInstalacao: dados.dataInstalacao || null })
    janela.value?.fechar()
  } catch (erro) {
    if (!(erro instanceof ErroApi)) throw erro
    // O 409 é sempre de nome repetido (SPEC-02), então aparece junto ao campo nome
    erros.value = erro.status === 409 ? { nome: erro.message } : erro.campos
    if (Object.keys(erros.value).length === 0) erroGeral.value = erro.message
    await nextTick()
    formulario.value?.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus()
  } finally {
    salvando.value = false
  }
}

const acessibilidade = (campo: string) => ({
  'aria-invalid': campo in erros.value,
  'aria-describedby': campo in erros.value ? `erro-${campo}` : undefined,
})
</script>

<template>
  <Janela
    ref="janela"
    :titulo="equipamento ? 'Editar equipamento' : 'Novo equipamento'"
    @fechar="emit('fechar')"
  >
    <form ref="formulario" class="formulario" novalidate @submit.prevent="enviar">
      <p v-if="erroGeral" class="erro erro--geral" role="alert">{{ erroGeral }}</p>

      <div>
        <label for="nome">Nome</label>
        <input id="nome" v-model="dados.nome" class="campo" autofocus v-bind="acessibilidade('nome')" />
        <p v-if="erros.nome" id="erro-nome" class="erro">{{ erros.nome }}</p>
      </div>

      <div>
        <label for="tipo">Tipo</label>
        <select id="tipo" v-model="dados.tipo" class="campo" v-bind="acessibilidade('tipo')">
          <option :value="null" disabled>Selecione</option>
          <option v-for="(rotulo, tipo) in ROTULOS_TIPO" :key="tipo" :value="tipo">{{ rotulo }}</option>
        </select>
        <p v-if="erros.tipo" id="erro-tipo" class="erro">{{ erros.tipo }}</p>
      </div>

      <div>
        <label for="dataInstalacao">Data de instalação</label>
        <input
          id="dataInstalacao"
          v-model="dados.dataInstalacao"
          type="date"
          class="campo"
          v-bind="acessibilidade('dataInstalacao')"
        />
        <p v-if="erros.dataInstalacao" id="erro-dataInstalacao" class="erro">
          {{ erros.dataInstalacao }}
        </p>
      </div>

      <div v-if="!equipamento">
        <label for="status">Status</label>
        <select id="status" v-model="dados.status" class="campo" v-bind="acessibilidade('status')">
          <option
            v-for="(rotulo, status) in ROTULOS_STATUS"
            :key="status"
            :value="status"
            class="opcao-status"
            :style="{ '--cor-do-status': CORES_STATUS[status].faixa }"
          >
            {{ rotulo }}
          </option>
        </select>
        <p v-if="erros.status" id="erro-status" class="erro">{{ erros.status }}</p>
      </div>

      <div class="acoes">
        <button type="button" class="botao botao--secundario" @click="janela?.fechar()">Cancelar</button>
        <button type="submit" class="botao" :disabled="salvando">Salvar</button>
      </div>
    </form>
  </Janela>
</template>

<style scoped>
.formulario {
  display: flex;
  flex-direction: column;
  gap: var(--espaco-4);
}

label {
  display: block;
  margin-bottom: var(--espaco-1);
  font: 600 14px/1.4 var(--fonte-titulo);
}

.campo[aria-invalid='true'] {
  border-color: var(--status-critico);
}

.erro {
  margin-top: var(--espaco-1);
  color: var(--status-critico);
}

.erro--geral {
  margin: 0;
  padding: var(--espaco-2) var(--espaco-3);
  border-radius: var(--raio-botao);
  background: var(--status-critico-fundo);
}

.acoes {
  display: flex;
  justify-content: flex-end;
  gap: var(--espaco-2);
}
</style>
