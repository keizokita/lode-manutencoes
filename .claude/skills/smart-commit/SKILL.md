---
name: smart-commit
description: Revisa as mudanças não commitadas, agrupa por intenção em commits atômicos, propõe um plano para aprovação, commita e dá push. Use SEMPRE que pedirem para commitar, "organizar os commits", "separar as mudanças em commits", "fazer commit e push", "revisar e commitar meu trabalho", "quebrar esse diff em commits", "limpar o working tree", ou equivalente em inglês (commit this, split into commits, commit and push) — mesmo sem a palavra "skill".
---

# smart-commit

Revisar um diff como um engenheiro sênior faria antes de commitar: agrupar por
**intenção**, não por arquivo, e deixar um histórico que alguém consegue ler,
bissectar e reverter commit a commit.

Nunca commite nem dê push sem mostrar o plano e receber confirmação.

## 1. Levantamento

```bash
git status --short --untracked-files=all
git diff                 # unstaged
git diff --cached        # staged
git log --oneline -10
git remote -v && git branch -vv
```

Do `git status`, separe: novos (`??`/`A`), removidos (`D`), renomeados (`R`),
modificados (`M`). Para arquivo novo, `git diff` não mostra nada — use
`git diff --no-index /dev/null <arquivo>` ou leia o arquivo.

**Antes de qualquer coisa, cheque o que não deveria entrar:**

```bash
git status --short --untracked-files=all | grep -Ei 'node_modules|\.env|dist/|build/|\.pem$|\.key$|credential|secret'
git check-ignore -v <caminho-suspeito>    # sem saída = NÃO está ignorado
```

Se algo assim aparecer, **pare e alerte** antes de propor o plano. Proponha
adicionar ao `.gitignore` em vez de commitar. Se um segredo já estiver no
histórico, diga que remover exige reescrever histórico e pergunte.

## 2. Ler o padrão do repositório

O `git log --oneline -10` manda, não a sua preferência. Detecte:

- **Conventional Commits** (`feat:`, `fix:`) → use o mesmo.
- **Prefixo de tarefa/backlog** (`B5+B6+B7: fila durável de swipes`) → use o
  mesmo esquema de ID, extraindo os IDs do branch, do backlog ou dos
  comentários do código.
- **Gitmoji**, texto livre, outro → espelhe.
- **Idioma**: escreva na língua do histórico, não na do seu prompt.
- **Trailers**: se os commits recentes têm `Co-Authored-By` ou `Signed-off-by`,
  mantenha.

Só use Conventional Commits (`feat|fix|refactor|docs|test|chore|style|perf|build|ci`)
quando **não houver** padrão discernível.

**Histórico misto é comum e não é bagunça.** Um repo pode usar ID de backlog no
trabalho de feature (`B5+B6+B7: fila durável de swipes`) e Conventional nos
commits de manutenção (`chore: versiona config`, `fix(web): …`). Nesse caso
escolha pelo *tipo* da mudança que está commitando, não pelo commit mais
recente: feature planejada segue o esquema de ID; ajuste periférico segue o
Conventional. Na dúvida, mostre as duas opções no plano.

Veja também `git log -3 --format='%B'` para o estilo de corpo: alguns repos
esperam corpo longo explicando o porquê; outros só o título.

## 3. Agrupar por intenção

Cada commit é **uma unidade lógica independente**. Separe:

- funcional × estilístico/formatação
- refactor × feature nova × correção de bug
- produção × teste × documentação × config/CI × dependências

Cada commit deve deixar o build de pé, ser revertível sozinho, e ser pequeno.
Um arquivo tocado por duas intenções vira dois commits (§4).

**Não force fragmentação artificial.** Um typo é um commit. Se tudo pertence à
mesma intenção, é um commit só — diga isso em vez de inventar divisões.

Se um hunk couber em duas categorias, **pergunte**, não assuma.

## 4. Separar por hunk (não-interativo)

`git add -p` é interativo e não funciona neste harness. Use patch recortado:

```bash
git diff -- <arquivo> > /tmp/full.patch
grep -c '^@@' /tmp/full.patch          # quantos hunks
```

Escolha os hunks do commit atual pelo índice (1-based) e recorte:

```bash
awk -v want="1,3" '
  BEGIN { n=split(want,a,","); for (i=1;i<=n;i++) keep[a[i]+0]=1 }
  /^@@/ { h++; inh=(h in keep) }
  { if (h==0 || inh) print }
' /tmp/full.patch > /tmp/sel.patch

git apply --cached --check /tmp/sel.patch   # ensaio: falha sem sujar o index
git apply --cached /tmp/sel.patch
```

O que sobrou continua unstaged para os próximos commits. Confira sempre com
`git diff --cached --stat` e `git diff --stat` antes de commitar.

Para arquivo inteiro, `git add <arquivo>` basta — não complique.

## 5. Ordenar

Dependências antes de quem as usa; mudanças estruturais e refactors antes das
features que se apoiam neles; correções de bug isoladas quando der. O objetivo
é que qualquer prefixo do histórico compile.

## 6. Branch de contexto

**Nunca commite nem dê push direto em `main`.** Todo lote vai para um branch
nomeado pelo contexto, para o histórico do remoto virar uma árvore legível em
vez de uma fila.

Um branch por **contexto**, não por commit: vários commits atômicos que servem
à mesma intenção moram no mesmo branch.

Nomenclatura — espelhe o padrão de mensagem detectado na §2:

| Histórico usa | Branch |
|---|---|
| ID de backlog (`D5:`, `A1+A3:`) | `s7/deploy-neon-fly-pages`, `d5/perfil-publico` |
| Conventional Commits | `feat/fila-de-swipes`, `fix/cursor-do-feed`, `chore/ci` |

Minúsculas, hífens, sem acento, escopo curto. O slug descreve o contexto, não
os arquivos.

Sempre parta da base atualizada, nunca do working tree como estiver:

```bash
git fetch origin
git switch -c <nome> origin/main    # branch novo a partir do remoto
```

Se já estiver num branch de contexto adequado, siga nele. Se estiver em `main`
com alterações não commitadas, o `switch -c` as leva junto — é o que queremos.

**Lote com mais de um contexto:** proponha um branch por contexto e trate um de
cada vez. Commite o primeiro contexto, `git stash` no resto, push, volte para a
base (`git switch -c <outro> origin/main`), `git stash pop`, repita. Diga isso
no plano da §7 — não misture contextos num branch só "porque é mais rápido".

Depois do push (§10), ofereça o link de PR em vez de mergear sozinho:
`https://github.com/<owner>/<repo>/compare/main...<branch>?expand=1`.

Merge para `main` é decisão do usuário. Se o CI só deploya em `main`, **diga
isso** — o push no branch roda os checks mas não publica nada.

## 7. Plano e confirmação

Mostre, **antes de commitar**:

1. Resumo do que foi encontrado (arquivos alterados, por categoria).
2. Plano numerado: para cada commit, os arquivos/hunks e a mensagem proposta.
3. Diff resumido de cada grupo (`--stat` já serve).

Peça confirmação com `AskUserQuestion` (aprovar / ajustar / cancelar). Só siga
depois do "sim". Se o usuário pedir ajuste, refaça o plano e pergunte de novo.

## 8. Commitar

Mensagem multilinha via arquivo, para não brigar com aspas:

```bash
git commit -F /tmp/msg.txt
```

Título no imperativo, ≤72 caracteres. Corpo explicando o **porquê** quando a
mudança não é óbvia. Referencie issue/ticket se der para identificar no nome do
branch, no código ou nos docs do projeto. **Nunca** ponha chave, token ou
credencial na mensagem.

Depois de cada commit, confira que o restante continua lá (`git status --short`).

## 9. Antes do push

```bash
git fetch                     # se houver remote
git status -sb                # ahead/behind
```

Rode o check do projeto se existir comando padrão — `npm test`/`npm run check`,
`Makefile`, `pytest`, `cargo test`. **Informe a falha, não bloqueie**: a decisão
de dar push mesmo assim é do usuário. Se o teste precisa de infra que não está
de pé (banco, docker), diga isso em vez de reportar como falha do código.

Se o branch divergiu do remoto, avise e proponha `--rebase`. Não resolva
sozinho.

## 10. Push

Peça confirmação **de novo**, separada da confirmação dos commits.

```bash
git push                              # branch já com upstream
git push -u origin <branch>           # primeira vez
```

**Sem remote configurado** (`git remote -v` vazio → `git push` responde
`fatal: No configured push destination.`): faça os commits, avise que não há
remote e mostre o comando para criar (`git remote add origin <url>`). Não crie
repositório remoto por conta própria.

## 11. Relatório final

```bash
git log --oneline -<n>
```

Liste hash curto + mensagem de cada commit criado e o status do push (feito,
pulado por falta de remote, ou recusado).

## Regras invioláveis

- **Nunca reescrever histórico já publicado** (rebase, amend, force push) sem
  pedido explícito e confirmação, destacando o risco.
- **Nunca commitar ou pushar direto em `main`** (§6). Branch de contexto sempre,
  merge é decisão do usuário.
- **Nunca `--force`**. Se for inevitável, `--force-with-lease`, e só após o
  usuário confirmar entendendo que pode sobrescrever trabalho alheio.
- **Nunca commitar** build artifacts, `node_modules/`, `.env`, credenciais.
- **Nunca `git add -A` sem olhar** o que isso arrasta.
- Em dúvida sobre agrupamento ou mensagem: pergunte.
