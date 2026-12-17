<script setup lang="ts">
import {
  faAngleLeft,
  faAngleRight,
  faAnglesLeft,
  faAnglesRight,
  faCalendarDays,
} from '@fortawesome/free-solid-svg-icons'
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'
import { computed, ref, useTemplateRef } from 'vue'

defineOptions({ inheritAttrs: false })
/** aaaa-mm-dd, como no <input type="date"> */
const data = defineModel<string | null>({ required: true })

const SEMANA = ['D', 'S', 'T', 'Q', 'Q', 'S', 'S']

const calendario = useTemplateRef('calendario')
const hoje = paraIso(new Date())
/** Primeiro dia do mês que está na tela */
const mes = ref(inicioDoMes(hoje))

const titulo = computed(() =>
  mes.value.toLocaleDateString('pt-BR', { month: 'long', year: 'numeric' }),
)
const dias = computed(() => {
  const ultimo = deslocar(mes.value, 1)
  ultimo.setDate(0)
  const prefixo = paraIso(mes.value).slice(0, 8)
  return Array.from(
    { length: ultimo.getDate() },
    (_, indice) => prefixo + String(indice + 1).padStart(2, '0'),
  )
})

// toISOString usaria UTC e poderia trocar o dia
function paraIso(dia: Date) {
  const ano = String(dia.getFullYear()).padStart(4, '0')
  const doisDigitos = (numero: number) => String(numero).padStart(2, '0')
  return `${ano}-${doisDigitos(dia.getMonth() + 1)}-${doisDigitos(dia.getDate())}`
}

function inicioDoMes(iso: string) {
  return new Date(`${iso.slice(0, 8)}01T00:00`)
}

function deslocar(inicio: Date, meses: number) {
  const outro = new Date(inicio)
  outro.setMonth(outro.getMonth() + meses)
  return outro
}

function porExtenso(iso: string) {
  return new Date(`${iso}T00:00`).toLocaleDateString('pt-BR', { dateStyle: 'long' })
}

function aoAlternar(evento: ToggleEvent) {
  if (evento.newState === 'open') mes.value = inicioDoMes(data.value || hoje)
}

function escolher(dia: string) {
  data.value = dia
  calendario.value?.hidePopover()
}
</script>

<template>
  <div class="data">
    <input v-model="data" type="date" class="campo" v-bind="$attrs" />
    <button type="button" class="icone abrir" aria-label="Abrir calendário" popovertarget="calendario">
      <FontAwesomeIcon :icon="faCalendarDays" />
    </button>

    <div id="calendario" ref="calendario" popover class="calendario" @beforetoggle="aoAlternar">
      <div class="topo">
        <button type="button" class="icone" aria-label="Ano anterior" @click="mes = deslocar(mes, -12)">
          <FontAwesomeIcon :icon="faAnglesLeft" />
        </button>
        <button type="button" class="icone" aria-label="Mês anterior" @click="mes = deslocar(mes, -1)">
          <FontAwesomeIcon :icon="faAngleLeft" />
        </button>
        <p class="mes" aria-live="polite">{{ titulo }}</p>
        <button type="button" class="icone" aria-label="Próximo mês" @click="mes = deslocar(mes, 1)">
          <FontAwesomeIcon :icon="faAngleRight" />
        </button>
        <button type="button" class="icone" aria-label="Próximo ano" @click="mes = deslocar(mes, 12)">
          <FontAwesomeIcon :icon="faAnglesRight" />
        </button>
      </div>

      <div class="dias">
        <span v-for="(letra, indice) in SEMANA" :key="indice" class="semana" aria-hidden="true">
          {{ letra }}
        </span>
        <button
          v-for="(dia, indice) in dias"
          :key="dia"
          type="button"
          class="dia"
          :style="indice === 0 ? { gridColumnStart: mes.getDay() + 1 } : undefined"
          :aria-label="porExtenso(dia)"
          :aria-pressed="dia === data"
          :aria-current="dia === hoje ? 'date' : undefined"
          @click="escolher(dia)"
        >
          {{ indice + 1 }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.data {
  position: relative;
  anchor-name: --campo-data;
}

.campo {
  padding-right: 44px;
  transition: border-color var(--duracao-rapida) var(--curva);
}

.campo:not([aria-invalid='true']):hover {
  border-color: var(--cor-primaria);
}

/* O botão ao lado abre o nosso calendário no lugar do calendário do navegador */
.campo::-webkit-calendar-picker-indicator {
  display: none;
}

.campo::-webkit-datetime-edit-day-field:focus,
.campo::-webkit-datetime-edit-month-field:focus,
.campo::-webkit-datetime-edit-year-field:focus {
  background: var(--cor-realce);
  color: var(--cor-primaria);
}

.icone,
.dia {
  display: grid;
  place-items: center;
  height: 36px;
  padding: 0;
  border: 1px solid transparent;
  border-radius: var(--raio-botao);
  background: transparent;
  color: var(--cor-texto);
  font: inherit;
  cursor: pointer;
  transition: var(--duracao-rapida) var(--curva);
  transition-property: background-color, color, scale;
}

.icone {
  width: 36px;
  color: var(--cor-primaria);
}

.icone:hover,
.dia:hover {
  background: var(--cor-realce);
  color: var(--cor-primaria);
}

.icone:active,
.dia:active {
  scale: 0.92;
}

.abrir {
  position: absolute;
  top: 2px;
  right: 2px;
}

.dia[aria-current] {
  border-color: var(--cor-primaria);
}

.dia[aria-pressed='true'] {
  background: var(--cor-primaria);
  color: var(--cor-superficie);
}

.topo {
  display: flex;
  align-items: center;
  margin-bottom: var(--espaco-2);
}

.mes {
  flex: 1;
  font: 600 14px/1.4 var(--fonte-titulo);
  text-align: center;
}

.mes::first-letter {
  text-transform: uppercase;
}

/* Sempre com espaço para 6 semanas, para a altura não mudar de um mês para outro */
.dias {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  grid-template-rows: 28px repeat(6, 36px);
}

.semana {
  color: var(--cor-texto-suave);
  font: 600 12px/28px var(--fonte-titulo);
  text-align: center;
}

.calendario {
  width: min(312px, calc(100vw - 2 * var(--espaco-4)));
  padding: var(--espaco-3);
  border: 1px solid var(--cor-borda);
  border-radius: var(--raio-botao);
  background: var(--cor-superficie);
  box-shadow: var(--sombra-card-destaque);
  opacity: 0;
  translate: 0 -8px;
  clip-path: inset(-32px -32px 100% -32px);
  transition: var(--duracao-media) var(--curva);
  transition-property: opacity, translate, clip-path, display, overlay;
  transition-behavior: allow-discrete;
}

.calendario:popover-open {
  opacity: 1;
  translate: 0;
  clip-path: inset(-32px);
}

@starting-style {
  .calendario:popover-open {
    opacity: 0;
    translate: 0 -8px;
    clip-path: inset(-32px -32px 100% -32px);
  }
}

/* Abaixo do campo; sem espaço, acima; sem espaço nos dois, sobre ele. Sem suporte, fica no centro da tela. */
@supports (position-area: block-end) {
  .calendario {
    position-anchor: --campo-data;
    position-area: block-end span-inline-end;
    position-try-fallbacks:
      flip-block,
      span-all span-inline-end;
    margin: var(--espaco-1) 0;
  }
}
</style>
