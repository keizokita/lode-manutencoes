# Instruções para o agente de desenvolvimento

Este projeto segue SDD (Spec-Driven Development). As specs aprovadas são a fonte da verdade.

## Antes de qualquer código
1. Leia `docs/specs/README.md`. Ele traz a ordem obrigatória de leitura, a ordem de execução por fases e as regras.
2. Leia as 6 specs de `docs/specs/` na ordem indicada (00 → 05).
3. Leia `docs/registro-de-decisoes.md` para entender o motivo de cada decisão.
4. Leia `docs/arquitetura.md` (visão geral e estrutura de pastas) e as ADRs de `docs/adr/`. Elas dizem *como* construir; as specs dizem *o quê*.
5. ADR com status "Em revisão" ainda não vale: ao chegar na parte que depende dela, pare e pergunte ao usuário.
6. A identidade visual está na SPEC-06. O logotipo da LODE vem só dos arquivos oficiais da RF-32: nunca desenhe nem altere um logotipo.

## Regras inegociáveis
- Não invente campos, valores, endpoints, telas ou regras fora das specs.
- Na dúvida, pergunte ao usuário. Não suponha.
- Não altere specs sem aprovação; toda mudança aprovada vai para `docs/registro-de-decisoes.md`.
- Siga as fases em ordem e uma funcionalidade por vez.
- Commits no formato `tipo(escopo): descrição no imperativo [SPEC-xx]`, em português (SPEC-05).
- Idioma do domínio e das mensagens: português.
