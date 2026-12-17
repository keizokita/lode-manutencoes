# 03 — Prompt do front-end e da entrega (Fases 5 e 6)

**Para:** agente de desenvolvimento · **Escrito por:** Claude, na conversa de planejamento · **Data:** 17/12/2026
Texto enviado ao agente, sem edição. O raciocínio por trás da estrutura está em [`README.md`](README.md).

````markdown
# Tarefa: front-end e entrega do teste técnico "Lode Manutenções" (Fases 5 e 6)

## Pré-requisito
As Fases 0 a 4 (back-end e testes) já estão concluídas e na `main`. Se não estiverem, pare e me avise.
Se o pacote `lode-manutencoes-docs.zip` vier anexado, substitua `CLAUDE.md`, `README.md` e `docs/` por ele **antes de tudo**. Ele traz a SPEC-06 aprovada. Faça isso num commit próprio:
`docs(docs): adiciona SPEC-06 de identidade visual [SPEC-06]`

## Leitura obrigatória, nesta ordem
1. `CLAUDE.md` e `docs/specs/README.md` (Fases 5 e 6, regras e armadilhas)
2. `docs/specs/03-interface.md` (o quê a tela faz)
3. `docs/specs/06-identidade-visual.md` (como a tela se parece: tokens, fontes, logotipo, componentes)
4. `docs/specs/02-api.md` (contrato que a tela consome)
5. `docs/specs/05-versionamento-entrega.md` (commits, README e tutorial do avaliador)
6. ADRs 0010 (filtros), 0011 (front-end) e 0012 (Docker Compose), e a seção de front-end de `docs/arquitetura.md`

Depois de ler, escreva um resumo curto do plano e liste lacunas ou contradições. Pare só se houver uma que impeça seguir.

## Escopo
- **Fase 5:** front-end completo (SPEC-03 + SPEC-06).
- **Fase 6:** README final, tutorial do avaliador e tag `v1.0.0`.
- Não altere o back-end, exceto para corrigir um bug que a tela revelar. Nesse caso, faça um commit `fix(backend)` separado e cite-o no relatório.

## Passo 1 — Estrutura do front-end
1. Crie `frontend/` com `npm create vue@latest`, na última versão estável (ADR-0002), com TypeScript. **Sem** Vue Router (a URL é sincronizada com `history.replaceState`, ADR-0010) e **sem** Pinia (ADR-0011).
2. Dependências: `axios`, `@fontsource/montserrat` (600, 700), `@fontsource/open-sans` (400, 600) e Font Awesome Free via npm, importando só os ícones usados (busca, editar, excluir, reativar, adicionar). Nenhuma biblioteca de componentes.
3. Siga a estrutura de pastas de `docs/arquitetura.md`. O front-end **não** tem utilitário de normalização de nomes: a busca é no servidor.
4. **Logotipo (SPEC-06, RF-32):** baixe os dois PNGs das URLs oficiais da tabela da RF-32 para `src/assets/marca/`, com os nomes da tabela. Use-os sem nenhuma alteração. Se o download falhar, pare e me peça os arquivos. Nunca desenhe, recrie ou substitua o logotipo.
5. `src/assets/tokens.css` com **todos** os tokens da tabela da SPEC-06, com os nomes e valores exatos. Nenhum componente usa cor, fonte, raio ou sombra fora dos tokens (CA-06.3).
6. `vite.config.ts`: proxy de `/api` para `http://localhost:8080`.
7. `frontend/Dockerfile` com build em múltiplos estágios (Node → nginx) e `nginx.conf` servindo a tela e encaminhando `/api` para o serviço `backend`. Adicione o serviço `frontend` ao `docker-compose.yml`.

## Passo 2 — Funcionalidades (Fase 5)
Uma funcionalidade por branch (`feat/<descricao-curta>`), com pull request, nesta ordem. Aplique a SPEC-06 em cada item, à medida que ele é construído:
1. RF-07 Listagem em cards + estados da tela (SPEC-03), com cabeçalho (RF-24, logotipo RF-32), título em minúsculas (RF-31), estados vazios no estilo "hello" (RF-30) e carregamento em arco (RF-28)
2. RF-08 Cor por status: faixa e selo com os tokens de status
3. RF-09 Filtro por nome no servidor: pausa de 300 ms, cancelamento da busca anterior (`AbortController`) e indicador em arco dentro do campo (ADR-0010)
4. RF-10 Formulário de cadastro e edição, em janela; erros 400/409 junto aos campos, com as mensagens da API
5. RF-11 Alteração de status no card; 422 exibido como mensagem
6. RF-12 Exclusão com confirmação (botão de perigo)
7. RF-18 Seletor Ativos/Desativados
8. RF-19 Card desativado com "Reativar"; 409 exibido como mensagem
9. RF-21 Filtros no endereço da página
10. RF-29 Arcos decorativos no cabeçalho (`aria-hidden`), por último

Commits em português, no formato `tipo(frontend): descrição no imperativo [SPEC-03]` ou `[SPEC-06]`.

## Regras inegociáveis
1. **Não invente:** nada de telas, campos, textos, cores ou comportamentos fora das specs. As mensagens de erro vêm da API.
2. **Na dúvida, pare e pergunte.**
3. **Não altere specs nem ADRs.** Proponha mudanças no relatório (próximo ID de decisão: D-057).
4. **Acessibilidade:** o status sempre aparece em texto, além da cor; contraste mínimo de 4,5:1 (CA-06.4); `prefers-reduced-motion` para o arco de carregamento.
5. **Logotipo:** só os arquivos oficiais, sem alterações.

## Como verificar antes de cada merge
- `npm run build` sem erros, inclusive de tipos.
- A tela funciona contra o back-end real (`docker compose up db` + back-end local + `npm run dev`).
- Os critérios de aceite da funcionalidade (CA-03.x e CA-06.x) conferidos no navegador. Liste no PR quais foram conferidos.
- Nenhuma cor em hexadecimal fora de `tokens.css` (por exemplo, `grep -rnE "#[0-9a-fA-F]{3,6}" src --include=*.vue --include=*.ts`).

## Passo 3 — Entrega (Fase 6)
1. `docker compose up --build` sobe banco, back-end e front-end do zero, numa máquina limpa (CA-05.4).
2. Complete o `README.md` que já existe, **mantendo a imagem de arquitetura no topo**:
   - "Como rodar", com e sem Docker;
   - "Como testar em 5 minutos" com os 9 passos da SPEC-05 (RF-20). Cada passo traz o resultado esperado e exemplos prontos (JSON para o Swagger e comandos `curl`);
   - "Evoluções futuras": ordens de serviço, reativação já entregue → remova se constar, busca indexada com `pg_trgm`.
3. Siga o tutorial você mesmo, passo a passo, e corrija o que não bater (CA-05.5).
4. Confira CA-05.1 a CA-05.5. Depois crie a tag `v1.0.0` na `main` e envie para o repositório remoto.

## Relatório ao terminar (ou ao parar por dúvida)
1. O que foi feito, por funcionalidade, com os critérios conferidos.
2. A lista de commits e PRs.
3. Desvios de versão ou de spec, com o motivo.
4. Resultado do teste numa máquina limpa e do tutorial do avaliador.
5. Dúvidas e sugestões, sem aplicá-las.
````
