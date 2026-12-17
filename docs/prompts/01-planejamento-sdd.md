# 01 — Planejamento com SDD (onde tudo começou)

**Ferramenta:** Claude (conversa de planejamento) · **Data:** 16 e 17/12/2026 · **Anexo:** PDF do teste técnico

## O pedido inicial (texto original do usuário)
> usando a metodologia de desenvolvimento SDD, vamos criar as specs divididas em partes de um teste técnico, primeiro sugira formatos e padrões para cada spec e vamos debater sobre antes de qualquer aprovação e como próximo passo vamos decidira a arquitetura desse mini projeto seguindo os requisitos que enviei, cada passo e decisão deverá ser guardada para apresentação mais tarde

## Por que ele foi escrito assim
| Trecho | Efeito |
|---|---|
| "usando a metodologia SDD" | Fixou o fluxo spec → arquitetura → código. A IA não podia começar programando |
| "primeiro sugira formatos e padrões" | A primeira entrega foi o *formato* das specs, não o conteúdo. O conteúdo veio depois, num formato já aprovado |
| "vamos debater antes de qualquer aprovação" | A IA propõe com recomendação e alternativas; quem decide é o usuário |
| "como próximo passo... a arquitetura" | Separou o *o quê* (specs) do *como* (ADRs) |
| "cada passo e decisão deverá ser guardada" | Deu origem ao [registro de decisões](../registro-de-decisoes.md), com IDs D-001 a D-080 |

## Como a conversa evoluiu
1. **Formatos** → template comum, IDs de rastreio, pasta `docs/` (Passo 1).
2. **Rodadas de debate** → em cada rodada, o usuário respondia citando trechos da proposta. Para não travar, foi combinada a regra "não comentado = aprovado".
3. **Specs prontas para outra sessão** → pedido do usuário: *"deixe as specs prontas para serem utilizadas em outra sessão de desenvolvimento e deixe claro a ordem de cada spec para não alucinar o agente de desenvolvimento"*. Daí vieram o índice com a ordem de leitura e execução, o `CLAUDE.md` e a lista de armadilhas.
4. **Arquitetura** → 13 ADRs. Uma delas (filtros) foi revista depois que o usuário perguntou: *"há alguma boa prática melhor para isso?"*.
5. **Identidade visual** → análise do site e do Instagram da LODE (SPEC-06).
6. **Prompts para o agente de desenvolvimento** → [02](02-prompt-backend.md) e [03](03-prompt-frontend.md).
