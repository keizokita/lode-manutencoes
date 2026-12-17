# Commits

Para quem vai avaliar: como ler o histórico deste repositório e como a skill smart-commit organiza os commits.

## O padrão
- Formato: `tipo(escopo): descrição no imperativo [SPEC-xx]`, em português.
- Tipos: `feat`, `fix`, `test`, `docs`, `refactor` e `chore`. Escopos: `backend`, `frontend`, `docs` e `infra`.
- Cada commit faz uma coisa só e cita a spec que a pediu. Regra completa: [SPEC-05](specs/05-versionamento-entrega.md).

## Exemplos reais
| Commit | Mensagem |
|---|---|
| [`215adfa`](https://github.com/keizokita/lode-manutencoes/commit/215adfa) | feat(backend): cria a entidade Equipamento com suas regras [SPEC-01] |
| [`0de8914`](https://github.com/keizokita/lode-manutencoes/commit/0de8914) | test(backend): garante que equipamento sem nome é recusado [SPEC-04] |
| [`f64ecaf`](https://github.com/keizokita/lode-manutencoes/commit/f64ecaf) | feat(frontend): aplica cor por status nos cards [SPEC-03] |
| [`949ed3a`](https://github.com/keizokita/lode-manutencoes/commit/949ed3a) | docs(docs): completa o README com o tutorial do avaliador [SPEC-05] |

## Commits por escopo
Contagem até a tag `v1.1.0`, sem os commits de merge:

| Escopo | Commits |
|---|---|
| `backend` | 24 |
| `frontend` | 26 |
| `docs` | 10 |
| `infra` | 3 |
| **Total** | **63** |

Para conferir:

```bash
git log --no-merges --format=%s v1.1.0 | grep -oE '\((backend|frontend|docs|infra)\)' | sort | uniq -c
```

Cada funcionalidade foi feita numa branch própria e entrou na `main` por pull request. Só o primeiro commit foi direto na `main`.

## A skill smart-commit
Uma *skill* é um arquivo de instruções que o agente de IA segue numa tarefa específica. A smart-commit foi criada pelo autor do projeto e está em [`.claude/skills/smart-commit/`](../.claude/skills/smart-commit/SKILL.md). Ela foi usada a partir da documentação da SPEC-07; os commits anteriores seguiram o mesmo padrão, sem a skill.

**Como acionar:** no Claude Code, com `/smart-commit` ou pedindo em texto (ex.: "separar as mudanças em commits").

**O que ela faz, em ordem:**
1. Levanta o que mudou e para se encontrar algo que não deveria entrar, como `.env`, chaves ou `node_modules`.
2. Lê o histórico e segue o padrão de mensagem que o repositório já usa.
3. Agrupa as mudanças **por intenção**, não por arquivo. Um arquivo com duas intenções vira dois commits.
4. Ordena os commits para que o projeto compile em qualquer ponto do histórico.
5. Usa uma branch por contexto, nunca a `main`.
6. Mostra o plano e só commita depois da confirmação.
7. Roda os testes do projeto, avisa se algo falhar e pede **outra** confirmação antes do push.
8. Termina com a lista de commits criados e a situação do push.

**O que ela nunca faz:** reescrever histórico publicado sem pedido explícito, usar `--force`, ou commitar credenciais e arquivos gerados. O merge na `main` é sempre decisão do usuário.
