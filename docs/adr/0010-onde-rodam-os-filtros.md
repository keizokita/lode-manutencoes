# ADR-0010 — Filtros no servidor

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-048 (substitui a versão de D-040) · **Pendência resolvida:** AQ-01
**Specs relacionadas:** SPEC-02 (RF-01), SPEC-03 (RF-09, RF-18, RF-21, CA-03.16)

## Contexto
Há três filtros: situação (ativos ou desativados), nome em tempo real e status (acrescentado pela D-066). A primeira versão desta ADR (D-040) filtrava o nome no navegador. Na revisão, o usuário pediu a melhor prática. O problema da primeira versão: a regra de comparação (ignorar maiúsculas, acentos e espaços nas pontas) ficaria escrita duas vezes, em Java e em TypeScript, e poderia divergir. Isso contraria o princípio P-04 (o servidor é a fonte da verdade).

## Decisão
Os filtros rodam no servidor, por `GET /api/equipamentos?ativo=true|false&nome=<termo>&status=<código>` (SPEC-02, RF-01).

1. **Pausa de digitação (debounce) de 300 ms:** a busca é enviada quando a pessoa para de digitar por 300 ms. Trocar o seletor Ativos/Desativados ou o status busca na hora.
2. **Cancelamento:** cada nova busca cancela a anterior ainda em andamento (`AbortController`, aceito pelo axios). Uma resposta atrasada nunca sobrescreve um resultado mais novo.
3. **Filtros no endereço da página:** `?ativo=false&nome=bom` fica sincronizado com a tela (`history.replaceState`, sem biblioteca de rotas). Ao abrir ou recarregar a página, os filtros do endereço são aplicados.
4. **Indicador discreto de busca:** durante a busca, a lista atual continua visível com um indicador leve; o estado "Carregando" da SPEC-03 fica só para a primeira carga.
5. **No servidor:** o termo é normalizado pelo mesmo utilitário da ADR-0005 e comparado com `nome_normalizado` por "contém" (`LIKE %termo%`), com os caracteres `%` e `_` do termo escapados. Termo vazio ou só com espaços é ignorado.

A lógica fica no composable `useEquipamentos` (ADR-0011). O front-end não tem utilitário de normalização.

## Alternativas consideradas
- Filtrar o nome no navegador (versão D-040): instantâneo e simples, mas duplica a regra de comparação e não serve para listas grandes.
- Buscar a cada tecla, sem pausa: muitas requisições e respostas fora de ordem.
- Paginação: fora do escopo (SPEC-00).

## Consequências
**Positivas**
- Uma única regra de comparação, no back-end.
- Os dois filtros funcionam do mesmo jeito e servem para qualquer volume de dados.
- Recarregar ou compartilhar o link mantém os filtros.

**Negativas / cuidados**
- Uma requisição por pausa de digitação e um pouco mais de código no composable.
- O índice da ADR-0005 não acelera `LIKE %termo%`; para o volume de um teste técnico isso não importa (citar como evolução futura: índice trigram `pg_trgm`).
