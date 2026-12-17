# SPEC-05 — Versionamento e entrega

**Status:** Aprovada · **Versão:** 1.2 · **Data:** 16/12/2026
**Origem no teste:** Seção 4 (Exercício de Versionamento)
**Ordem:** 6ª de 6 · **Depende de:** SPEC-00 · **Vale durante:** todo o desenvolvimento, do primeiro ao último commit

## Contexto e objetivo
O teste avalia a organização e a rastreabilidade pelo histórico do Git. Os commits devem mostrar a evolução do projeto em Backend, Frontend e Documentação. O código fica num repositório público.

## Requisitos
- **RF-13 — Commits frequentes e descritivos.** Cada commit faz uma coisa só e a descreve com clareza.
- **RF-14 — Evolução visível.** O histórico mostra as etapas: documentação (specs) → arquitetura → back-end com testes → front-end → documentação final.
- **RF-15 — Repositório público.** Código no GitHub, com acesso liberado para visualização (D-024).
- **RF-16 — README.** Começa com a imagem de arquitetura `docs/imagens/arquitetura.png` (D-049). Explica o projeto, como rodar, a stack, as decisões, onde estão as specs e as evoluções futuras (ex.: ordens de serviço).
- **RF-20 — Tutorial do avaliador (D-047).** O README tem uma seção "Como testar em 5 minutos", com passos numerados e exemplos prontos para copiar:
  1. Subir tudo: `docker compose up --build`, com as portas e os endereços da tela e do Swagger UI.
  2. Abrir o Swagger UI e cadastrar um equipamento (RF-03), com um JSON de exemplo.
  3. Listar (RF-01) e buscar por id (RF-02).
  4. Alterar o status (RF-05) e ver o 422 ao repetir o mesmo status.
  5. Tentar cadastrar sem nome e ver o 400 com a lista de campos.
  6. Tentar cadastrar um nome repetido e ver o 409.
  7. Desativar (RF-06), listar com `ativo=false` e reativar (RF-17).
  8. Abrir a tela e conferir cores por status, filtro por nome em tempo real e o seletor Ativos/Desativados.
  9. Rodar os testes: `./mvnw test` dentro de `backend/`.

  Cada passo diz o resultado esperado. Os mesmos exemplos aparecem também como comandos `curl`, para quem preferir o terminal.

## Padrão de commit (D-005)
Formato: `tipo(escopo): descrição no imperativo [SPEC-xx]`

| Tipo | Uso |
|---|---|
| `feat` | Nova funcionalidade |
| `fix` | Correção |
| `test` | Testes |
| `docs` | Specs, ADRs, README, registro de decisões |
| `refactor` | Melhoria sem mudar comportamento |
| `chore` | Configuração, dependências, infraestrutura |

Escopos: `backend`, `frontend`, `docs`, `infra`.

Exemplos:
- `docs(docs): adiciona spec do domínio Equipamento [SPEC-01]`
- `feat(backend): cria cadastro de equipamento [SPEC-02]`
- `test(backend): garante que equipamento sem nome é recusado [SPEC-04]`
- `feat(frontend): aplica cor por status nos cards [SPEC-03]`

## Branches (D-022)
- `main` sempre estável.
- Uma branch por funcionalidade, criada a partir da `main`, com nome `tipo/descricao-curta` (ex.: `feat/cadastro-equipamento`).
- Cada branch volta para a `main` por pull request, com título no mesmo padrão dos commits e a lista de critérios atendidos na descrição.

## Entrega (D-023)
- Ao final, criar a tag `v1.0.0` na `main`.

## Critérios de aceite
- **CA-05.1** — Dado o histórico, quando lido do início ao fim, então dá para ver em que ordem cada parte foi feita.
- **CA-05.2** — Dado qualquer commit de funcionalidade, quando lido, então ele cita a spec correspondente.
- **CA-05.3** — Dado o link do repositório, quando aberto sem login, então o código e o README estão visíveis.
- **CA-05.4** — Dado o README, quando seguido passo a passo numa máquina limpa, então o sistema sobe e funciona.
- **CA-05.5** — Dado o tutorial do avaliador, quando cada passo for seguido, então o resultado obtido é o que o passo descreve.

## Histórico de decisões
- 16/12/2026 — D-005, D-022, D-023, D-024 incorporadas.
- 16/12/2026 — v1.1: reativação saiu das evoluções futuras (D-027).
- 17/12/2026 — v1.2: tutorial do avaliador no README (D-047) e imagem de arquitetura no topo (D-049).
