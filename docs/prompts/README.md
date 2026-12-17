# Principais prompts do projeto

Este projeto foi planejado numa conversa com o Claude e implementado por um agente de IA. Esta pasta mostra os prompts que conduziram o trabalho e o raciocínio por trás deles. A ideia central: **a IA executa, mas as decisões são do desenvolvedor**, e cada uma está registrada.

| # | Prompt | Quem recebeu | O que produziu |
|---|---|---|---|
| 01 | [Planejamento com SDD](01-planejamento-sdd.md) | Claude (conversa) | Specs, ADRs, identidade visual, registro de decisões |
| 02 | [Back-end](02-prompt-backend.md) | Agente de desenvolvimento | Fases 0 a 4: estrutura, domínio, API, testes |
| 03 | [Front-end e entrega](03-prompt-frontend.md) | Agente de desenvolvimento | Fases 5 e 6: tela, README, tutorial, tag |
| 04 | Relato do agente *(a preencher pelo agente, SPEC-07)* | — | Como o agente usou os prompts e onde precisou perguntar |

## Fluxo de pensamento na construção dos prompts
O problema a resolver: um agente de IA que não participou do planejamento tende a **preencher lacunas inventando**. Cada seção dos prompts de desenvolvimento existe para fechar uma dessas brechas.

| Seção | Problema que resolve |
|---|---|
| **Contexto** curto | O agente sabe o que é o projeto e que o trabalho é implementar, não decidir |
| **Escopo** com o que *não* fazer | Impede que ele adiante fases (ex.: começar o front antes da identidade visual existir) |
| **Leitura obrigatória em ordem** | As specs dependem umas das outras; lidas fora de ordem, geram interpretações erradas |
| **Resumo antes de começar** | Mostra se ele entendeu, antes de qualquer código |
| **Passos na ordem das specs**, citando os IDs | Cada passo aponta para a regra exata (RN, RF, CA), em vez de descrevê-la de novo |
| **Regras inegociáveis** | "Não invente", "na dúvida, pare e pergunte", "não altere specs" |
| **Armadilhas** | As regras que mais induzem a erro, ditas em uma linha cada (ex.: "Desativado não é status") |
| **Como verificar** | Critério objetivo de pronto antes de cada merge |
| **Relatório** | O agente devolve o que fez, os desvios e as dúvidas. O desenvolvedor decide, e a decisão entra no registro |

Duas escolhas a mais:
- **Prompt curto, spec longa.** O detalhe fica nas specs e ADRs, que já foram revisadas; o prompt só diz a ordem e os limites. Assim não existem duas versões da mesma regra.
- **Pontos de parada.** O back-end para ao fim da Fase 4 para revisão antes do front-end. Erros encontrados cedo custam menos.
