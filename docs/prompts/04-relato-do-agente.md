# 04 — Relato do agente de desenvolvimento

**Quem escreve:** Claude Code, o agente que implementou o projeto · **Data:** 17/12/2026

## O que recebi, em ordem
1. **[Prompt do back-end](02-prompt-backend.md):** Fases 0 a 4.
2. **Ajuste de ambiente:** fuso horário no Docker Compose e instalação do Java 27.
3. **[Prompt do front-end](03-prompt-frontend.md):** Fases 5 e 6.
4. **Três rodadas de melhorias**, pedidas depois de o usuário ver a tela: título sem rótulo repetido; novos tipos, filtro por status e animações; calendário próprio e realce das opções.
5. **Fase 7:** esta documentação.

## Onde parei para perguntar
| Dúvida | O que foi decidido |
|---|---|
| As specs não traziam o texto de vários erros | O usuário aprovou os textos propostos (D-058) |
| O que fazer se `ativo` vier no cadastro | Ignorar o campo (D-059) |
| A ADR-0008 mandava responder 500 também para rota inexistente | Manter 404, 405 e 415 (D-060) |
| Textos de sucesso e palavra dos estados vazios | Aprovados (D-061, D-062) |
| O site da LODE recusou o download do logotipo | O usuário salvou os arquivos oficiais |
| O pacote da Fase 7 repetia IDs já usados (D-057 a D-065) | Renumerar o pacote, sem perder nenhuma decisão |

## Desvios
- **Versões:** nenhum desvio da ADR-0002.
- **Além das specs originais:** cinco tipos novos, filtro por status e calendário. Foram pedidos do usuário, e cada um entrou na spec e no registro antes do código (D-065 a D-070).
- **Ordem da entrega:** a tag `v1.0.0` foi criada no fim da Fase 6, antes de existirem as Fases 7 e 8.

## O que os testes e a tela revelaram
- A API aceitava `"tipo": 0` como Bomba e datas fora do formato. As duas entradas passaram a ser recusadas.
- O contêiner usava UTC. À noite, no Brasil, aceitaria uma data de instalação futura (D-057).
- Um teste do filtro por status ficou de fora por engano num commit. Percebi pela contagem de testes, e ele entrou em seguida.

## Como usei a skill smart-commit
Só na Fase 7. Ela separou os guias em um commit por intenção, mostrou o plano e esperou a confirmação do usuário. Nas fases anteriores segui o padrão da SPEC-05 sem a skill.

## O que nas specs ajudou
- IDs em tudo: cada teste e cada commit aponta para a regra que atende.
- A lista de armadilhas, principalmente "Desativado não é status".
- Critérios no formato Dado/Quando/Então, que viraram testes quase diretamente.

## O que poderia ser mais claro
- Trazer todos os textos de erro e de sucesso desde o início. Foi o que mais gerou perguntas.
- Dizer quando um valor é exemplo e quando é definitivo (ex.: a palavra "opa").
- Reservar faixas de IDs quando o planejamento e o desenvolvimento avançam em paralelo.
