# SPEC-00 — Constituição do projeto

**Status:** Aprovada · **Versão:** 1.1 · **Data:** 16/12/2026
**Origem no teste:** Seções 1 e 2 (contexto e requisitos técnicos)
**Ordem:** 1ª de 6 · **Depende de:** nada · **Vale para:** todas as outras specs

## Contexto e objetivo
A empresa fictícia "Lode Manutenções" precisa de um módulo pequeno para acompanhar os equipamentos dos poços artesianos e indicar quais precisam de manutenção.
Esta Constituição define os princípios e as regras fixas que valem para todas as outras specs. É a única spec que menciona tecnologia (D-003).

## Princípios
- **P-01 — Spec antes do código.** Nenhuma funcionalidade é implementada sem uma spec aprovada. Se o código precisar divergir, a spec é atualizada primeiro, com aprovação do usuário.
- **P-02 — Simplicidade.** Só se constrói o que as specs pedem. Ideias extras vão para "Evoluções futuras" no README.
- **P-03 — Rastreabilidade.** Regras (RN), requisitos (RF/RNF), critérios de aceite (CA) e testes (T) têm IDs. Testes e commits citam esses IDs (D-004).
- **P-04 — O servidor é a fonte da verdade.** Toda regra de negócio é validada no back-end. A interface pode validar antes, mas só para dar retorno mais rápido ao usuário.
- **P-05 — Português no domínio.** Nomes do domínio seguem o teste (`Equipamento`, `dataInstalacao`). Commits em português (D-005).

## Stack obrigatória (imposta pelo teste)
| Camada | Tecnologia |
|---|---|
| Back-end | Java com Spring Boot |
| Front-end | Vue.js 3 |
| Banco de dados | PostgreSQL |
| Testes unitários | JUnit |
| Versionamento | Git, com repositório público no GitHub (D-024) |

Versões, bibliotecas complementares e organização do código são decididas no Passo 2 (arquitetura) e registradas em `docs/adr/`.

## Escopo
**Dentro:**
- Cadastro, consulta, edição e desativação (exclusão lógica) de equipamentos.
- Consulta e reativação de equipamentos desativados (D-027).
- Alteração de status de um equipamento.
- Listagem em cards com cor por status, filtro por nome em tempo real e filtro de ativos/desativados.
- Testes unitários com JUnit.
- Histórico de commits e documentação.

**Fora:**
- Ordens de serviço como entidade própria (D-007).
- Login, usuários e permissões.
- Histórico de mudanças de status.
- Paginação e relatórios.
- Testes no front-end (D-021).

## Definition of Done
Uma funcionalidade está pronta quando:
1. Todos os critérios de aceite ligados a ela são atendidos.
2. Os testes ligados a ela passam.
3. Os commits citam o ID da spec.
4. O README explica como usar ou rodar, quando aplicável.

## Histórico de decisões
- 16/12/2026 — Escopo definido conforme D-001, D-007, D-021, D-024 e D-025.
- 16/12/2026 — v1.1: consulta e reativação de desativados entram no escopo (D-027).
