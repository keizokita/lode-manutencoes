# SPEC-07 — Documentação para quem vai avaliar

**Status:** Aprovada · **Versão:** 1.1 · **Data:** 17/12/2026
**Origem:** pedido do usuário (Passo 4, D-071 a D-078)
**Ordem:** 8ª · **Depende de:** todas as anteriores e do código pronto · **Vale para:** Fases 7 e 8

## Contexto e objetivo
Quem avalia o teste deve entender em poucos minutos **o que** foi feito, **como** e **por quê**, sem ler o projeto inteiro. O README é a vitrine; os detalhes ficam em guias curtos em `docs/`.

O trabalho foi dividido em duas partes:
- **Parte do Claude (já pronta):** o que não depende do código.
- **Parte do agente de desenvolvimento (Fase 7):** o que depende do código real.

Depois, as duas partes são **mescladas** (Fase 8), de forma organizada e concisa.

## Os 8 tópicos e onde ficam
| # | Tópico | Documento | Feito por |
|---|---|---|---|
| 1 | Formato dos commits e skill smart-commit | `docs/commits.md` + `.claude/skills/smart-commit/` | Agente (RF-37) |
| 2 | Modelagem do banco, em imagem | `docs/imagens/modelo-banco.png` (pronta) + `docs/banco-de-dados.md` | Claude (imagem) + Agente (RF-38) |
| 3 | Principais decisões técnicas | `docs/decisoes-principais.md` | Claude (pronto) |
| 4 | Principais prompts e o raciocínio | `docs/prompts/` | Claude (01 a 03, prontos) + Agente (04, RF-40) |
| 5 | Specs e seus nomes | `docs/specs/README.md`, seção "Para quem vai avaliar" | Claude (pronto) |
| 6 | Como acessar o banco | `docs/banco-de-dados.md` | Agente (RF-38) |
| 7 | Onde estão as principais classes | `docs/guia-do-codigo.md`: diagrama de classes (PNG) + mapa | Agente (RF-44 e RF-39) |
| 8 | Motivação da organização de pastas | `docs/guia-do-codigo.md` | Claude (pronto) |

## Requisitos — parte do agente (Fase 7)
- **RF-37 — Commits e skill smart-commit.**
  1. Copiar a skill smart-commit completa (todos os arquivos dela) para `.claude/skills/smart-commit/`, sem segredos nem caminhos pessoais da máquina.
  2. Escrever `docs/commits.md` com:
     - o padrão de commit da SPEC-05, em 3 linhas, com link para ela;
     - o que a skill smart-commit faz e como é usada (comando ou forma de acionar), descrito **a partir do próprio arquivo da skill**, sem inventar comportamento;
     - de 3 a 5 commits **reais** do histórico (hash curto + mensagem), um de cada escopo (`backend`, `frontend`, `docs`);
     - a contagem de commits por escopo (mostra a evolução pedida na Atividade 4 do teste).
- **RF-38 — Banco de dados.** Escrever `docs/banco-de-dados.md` com:
  1. a imagem `docs/imagens/modelo-banco.png` no topo. Ela foi desenhada a partir da ADR-0006. **Conferir** com a migração real; se houver diferença, não editar a imagem: relatar a diferença;
  2. a versão em texto do modelo, em Mermaid (`erDiagram`), gerada a partir da migração real;
  3. um dicionário de dados curto: coluna, tipo, regra e RN ligada;
  4. **como acessar:** host, porta, banco, usuário e senha de desenvolvimento (os mesmos do `docker-compose.yml`); o comando pronto `docker compose exec db psql ...`; os dados para conectar no DBeaver ou no IntelliJ; e 4 a 6 consultas úteis prontas para copiar (ativos, desativados, contagem por status, ver o índice, histórico do Flyway).
- **RF-39 — Mapa das classes.** Preencher a seção "Onde estão as principais classes" de `docs/guia-do-codigo.md` com duas tabelas (back-end e front-end): arquivo com link relativo → responsabilidade em uma linha → spec ou ADR ligada. Só as peças principais (cerca de 10 no back-end e 8 no front-end). Se a estrutura real divergir de `docs/arquitetura.md`, relatar.
- **RF-44 — Diagrama de classes UML do back-end, em PNG (D-079).** Gerado **a partir do código real**, nunca de memória ou das specs:
  1. conteúdo: `Equipamento` (atributos e os métodos públicos que guardam as regras), os enums `Tipo` e `Status`, `EquipamentoService`, `EquipamentoController`, `EquipamentoRepository`, os DTOs e as exceções de domínio, com as ligações entre eles. Sem getters e setters, para o desenho ficar legível;
  2. fonte em Mermaid (`classDiagram`) em `docs/imagens/diagrama-classes.mmd`, exportada para `docs/imagens/diagrama-classes.png` (ex.: `npx @mermaid-js/mermaid-cli -i diagrama-classes.mmd -o diagrama-classes.png -w 2000 -b white`);
  3. a imagem entra em `docs/guia-do-codigo.md`, logo antes do mapa das classes, com uma frase explicando que as regras de negócio estão nos métodos da entidade (ADR-0004);
  4. se não conseguir gerar o PNG no ambiente, deixe o `.mmd` pronto e relate.
- **RF-40 — Relato do agente.** Escrever `docs/prompts/04-relato-do-agente.md`, com no máximo uma página:
  - quais prompts recebeu e em que ordem;
  - onde parou para perguntar e o que foi decidido;
  - desvios das specs ou das versões, e o motivo;
  - como usou a skill smart-commit;
  - o que nas specs ajudou e o que poderia ser mais claro.
- **RF-41 — Não reescrever a parte do Claude.** O agente não edita `docs/decisoes-principais.md`, `docs/prompts/01` a `03` e `README.md` da pasta, a seção "Para quem vai avaliar" de `docs/specs/README.md`, nem as seções de motivação de `docs/guia-do-codigo.md`. Correções ou sugestões vão no relatório.

## Requisitos — mesclagem (Fase 8, depois da revisão do usuário)
- **RF-42 — Seção "Para quem vai avaliar" no README.** Logo depois de "Como testar em 5 minutos": uma frase de abertura e 8 links, um por tópico, cada um com uma linha dizendo o que a pessoa encontra lá. As duas imagens (arquitetura e modelo do banco) aparecem no README.
- **RF-43 — Consolidação.** Revisão final de todos os guias juntos: sem repetição entre eles, linguagem simples, links funcionando. Só depois disso a tag de entrega é criada.

## Critérios de aceite
- **CA-07.1** — Dado o README, quando aberto no GitHub, então a seção "Para quem vai avaliar" leva aos 8 tópicos em no máximo um clique cada.
- **CA-07.2** — Dados `README.md` e `docs/banco-de-dados.md`, quando abertos no GitHub, então a imagem do modelo do banco aparece.
- **CA-07.3** — Dado o comando `psql` de `docs/banco-de-dados.md`, quando copiado e executado com o Compose no ar, então abre o banco do projeto.
- **CA-07.4** — Dado qualquer link de `docs/guia-do-codigo.md`, quando clicado, então abre um arquivo que existe.
- **CA-07.5** — Dado o repositório, quando listado, então `.claude/skills/smart-commit/` contém os arquivos da skill.
- **CA-07.6** — Dado qualquer commit citado em `docs/commits.md`, quando procurado pelo hash, então existe no histórico com aquela mensagem.
- **CA-07.7** — Dado qualquer guia de `docs/` desta spec, quando lido, então cabe em cerca de duas páginas.
- **CA-07.8** — Dado o diagrama de classes, quando comparado com o código, então toda classe e método mostrado existe com aquele nome.

## Perguntas (todas resolvidas)
- **PA-24 — Adminer.** Resolvida (D-074): **não incluir**. O acesso por `psql` e DBeaver da RF-38 basta.

## Histórico de decisões
- 17/12/2026 — v1.0 criada a partir do Passo 4 (D-071 a D-078).
- 17/12/2026 — v1.1: diagrama de classes UML em PNG (RF-44, D-079); Adminer descartado (D-074).
