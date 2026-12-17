# SPEC-04 — Qualidade e testes

**Status:** Aprovada · **Versão:** 1.1 · **Data:** 16/12/2026
**Origem no teste:** Atividade 3
**Ordem:** 5ª de 6 · **Depende de:** SPEC-01, SPEC-02

## Contexto e objetivo
O teste exige pelo menos dois testes unitários com JUnit:
1. Um equipamento não pode ser cadastrado sem nome.
2. A lógica de alteração de status funciona corretamente.

Esta spec liga cada teste às regras e aos critérios que ele garante (P-03). Testes só no back-end (D-021).

## Testes obrigatórios (prioridade máxima)
| ID | O que garante | Cenários | Regra | Critérios |
|---|---|---|---|---|
| T-01 | Não cadastra sem nome | Nome ausente · vazio · só espaços → recusado e nada é salvo | RN-01 | CA-01.1 |
| T-02 | Alteração de status funciona | Troca válida altera o status · troca para o mesmo status é recusada · valor fora da lista é recusado | RN-05, RN-07 | CA-01.5, CA-01.6, CA-01.7 |

## Testes extras (D-020)
Feitos depois dos obrigatórios, nesta ordem.

| ID | O que garante | Regra | Critérios |
|---|---|---|---|
| T-03 | Cadastro válido é salvo ativo; sem status vira "Operacional" | RN-06 | CA-01.2, CA-01.9 |
| T-04 | Data de instalação futura é recusada | RN-04 | CA-01.4 |
| T-05 | Edição não altera o status | RN-08 | CA-01.8 |
| T-06 | Equipamento inexistente gera "não encontrado" | — | CA-02.3 |
| T-07 | Nome repetido entre ativos é recusado; igual a um desativado é aceito; edição mantendo o próprio nome é aceita | RN-10 | CA-01.10, CA-01.11, CA-01.12 |
| T-08 | Desativação mantém o registro e o status; equipamento desativado não pode ser editado, ter status alterado nem ser desativado de novo; consulta de desativados traz só os desativados | RN-09 | CA-01.13, CA-01.14, CA-01.18 |
| T-09 | Reativação volta a ativo com o status de antes; é recusada se o equipamento já estiver ativo ou se o nome estiver em uso por outro ativo | RN-11 | CA-01.15, CA-01.16, CA-01.17 |
| T-10 | **Opcional, se der tempo.** A API devolve os códigos e o formato de erro da SPEC-02 | — | CA-02.1 a CA-02.14 |

## Convenções
- O nome do método descreve o comportamento: `naoDeveCadastrarSemNome`, `deveAlterarStatusQuandoNovoStatusForDiferente`.
- Cada teste tem uma descrição legível que cita o critério (ex.: "CA-01.1 — recusa cadastro sem nome").
- Estrutura interna: preparar → executar → verificar.
- Se vários cenários viram um teste parametrizado ou vários métodos é decidido na arquitetura.

## Critérios de aceite
- **CA-04.1** — Dado o projeto do back-end, quando os testes rodarem com um único comando, então T-01 e T-02 passam.
- **CA-04.2** — Dado qualquer teste, quando lido, então é possível saber qual critério ele cobre.

## Histórico de decisões
- 16/12/2026 — D-020 e D-021 incorporadas. T-07 e T-08 adicionados para cobrir D-025 e D-026.
- 16/12/2026 — v1.1: T-08 revisto e T-09 criado para a reativação (D-027 a D-029). O teste de API opcional passou a ser T-10.
