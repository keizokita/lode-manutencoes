import type { Directive } from 'vue'

const observador = new IntersectionObserver(
  (entradas) => {
    entradas
      .filter((entrada) => entrada.isIntersecting)
      .forEach(({ target }, ordem) => {
        const elemento = target as HTMLElement
        elemento.style.setProperty('--ordem', String(ordem))
        elemento.classList.add('surgir--visivel')
        observador.unobserve(elemento)
      })
  },
  { rootMargin: '0px 0px -40px' },
)

/** v-surgir: o elemento aparece, em sequência com os vizinhos, quando entra na tela (RF-34). */
export const vSurgir: Directive<HTMLElement> = {
  beforeMount: (elemento) => elemento.classList.add('surgir'),
  mounted: (elemento) => observador.observe(elemento),
  unmounted: (elemento) => observador.unobserve(elemento),
}
