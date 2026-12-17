# ADR-0011 — Organização do front-end

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-041 (+ D-044) · **Pendência resolvida:** —
**Specs relacionadas:** SPEC-03, SPEC-06

## Contexto
A SPEC-03 pede uma tela única com cards, formulário em janela, filtros e mensagens. O usuário quer uma identidade visual baseada na LODE (D-044), a ser definida na SPEC-06.

## Decisão
- **Sem biblioteca de componentes:** CSS próprio.
- **Tokens de design:** todas as cores, fontes, tamanhos, espaçamentos e raios ficam em variáveis CSS num único arquivo (`src/assets/tokens.css`). Nenhum componente usa cor ou fonte direto no código. Os valores vêm da SPEC-06 (aprovada em 17/12/2026).
- As cores de status (verde, âmbar, vermelho e cinza para desativado) também são tokens.
- **Estado:** um composable `useEquipamentos` concentra lista, carregamento, erros, operações e os filtros (com pausa de digitação, cancelamento e sincronia com o endereço da página, ADR-0010). Sem Pinia.
- **HTTP:** axios, com uma instância única e um interceptor que converte o formato de erro da SPEC-02 em mensagens para a tela.
- **Proxy:** o servidor de desenvolvimento do Vite encaminha `/api` para o back-end; em produção (Docker), o nginx faz o mesmo (ADR-0012). O back-end não precisa liberar CORS.
- Estrutura sugerida:
```
frontend/src/
├── assets/tokens.css
├── components/   EquipamentoCard, EquipamentoForm, FiltroNome, SeletorSituacao, ...
├── composables/  useEquipamentos.ts
├── services/     api.ts (axios)
├── utils/        formatarData.ts, urlFiltros.ts
└── constants/    rótulos e cores de tipo e status
```

## Alternativas consideradas
- Vuetify ou PrimeVue: aceleram, mas impõem a aparência da biblioteca e dificultam seguir a identidade da LODE.
- Pinia: útil com várias telas; aqui há uma só.
- fetch nativo: funciona, mas axios simplifica o tratamento de erros.
- Liberar CORS no back-end: configuração a mais e menos parecida com produção.

## Consequências
**Positivas**
- A identidade visual da LODE entra trocando um arquivo só.
- Mostra domínio de Vue sem esconder nada atrás de biblioteca.

**Negativas / cuidados**
- Mais CSS escrito à mão.
