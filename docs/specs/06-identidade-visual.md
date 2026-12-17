# SPEC-06 — Identidade visual (baseada na LODE)

**Status:** Aprovada · **Versão:** 1.3 · **Data:** 17/12/2026
**Origem:** pedido do usuário (D-044)
**Ordem:** 7ª · **Depende de:** SPEC-03 · **Vale para:** a Fase 5 (front-end). Tecnicamente, entra só em `src/assets/tokens.css` e nos estilos dos componentes (ADR-0011)

## Contexto e objetivo
A interface deve parecer da família visual da LODE (Lode Desenvolvimento de Software, Maringá-PR). As referências são o site oficial (https://www.lode.com.br/home), analisado em 17/12/2026 com estilos lidos direto da página, e o perfil da empresa no Instagram (@lode.welovecode), analisado no mesmo dia.

O objetivo é que o avaliador reconheça a identidade da empresa. As regras da SPEC-03 continuam valendo: as cores de status têm significado, e o status sempre aparece também em texto.

## O que o site da LODE usa (referência)
| Elemento | Valor observado |
|---|---|
| Cor principal (roxo) | `#820AD1`. Fundo do topo do site, cor do navegador (`theme-color`), textos de destaque e botão cheio |
| Cor secundária (ciano) | `#02E3E5`. Borda dos botões no fundo roxo, selo "WE LOVE CODE", fundo do rodapé, símbolos `< / >` |
| Acento (verde-limão) | aprox. `#D8E018`. Detalhe do logotipo na versão sobre ciano |
| Neutros | texto `#000000`, `#333333`, `#666666`, `#999999`, branco |
| Fonte de títulos | **Montserrat** 700 (título principal grande, branco sobre roxo) |
| Fonte de texto | **Open Sans** 400, ~15 px, entrelinha ~1,75 |
| Selo | pílula ciano (raio 16 px) com texto roxo em Montserrat 600, 12 px, maiúsculas, espaçamento entre letras 3,2 px |
| Botão sobre roxo | fundo transparente, borda 2 px ciano, texto branco em negrito 14 px, raio 8 px, espaçamento 8 × 16 px |
| Botão sobre branco | fundo roxo, texto branco, raio pequeno |
| Ícones | Font Awesome 5 |
| Tom | entusiasmado e direto: "We Love Code", "Apaixonados por tecnologia", símbolos de código `< / >` |

## O que o Instagram da LODE acrescenta (referência)
| Elemento | Observado nos posts |
|---|---|
| Conceito da marca | o logotipo é uma referência ao sinal gráfico de "loading" (carregando): algo em andamento e algo novo por vir. As letras são feitas de arcos e círculos incompletos |
| Arcos ciano | quartos de círculo em ciano completam as letras do logotipo |
| Linhas paralelas | números e formas desenhados com 2 a 3 linhas paralelas finas (ex.: o "20" dos 20 anos), às vezes nas cores roxo, ciano e limão |
| Letras gigantes vazadas | letras do logotipo enormes, só com o contorno fino, ao fundo dos posts |
| Palavra grande em minúsculas | títulos curtos e enormes em minúsculas e negrito ("hello"), em roxo sobre ciano |
| Limão como destaque | o ponto de exclamação e detalhes de destaque em verde-limão |
| Ciano como fundo | muitos posts usam o ciano como fundo inteiro, com texto roxo |
| Assinatura | "we ♥ code" pequeno no rodapé e "lode.com.br" no canto |

## Requisitos
- **RF-22 — Paleta da LODE.** Roxo `#820AD1` como cor principal, ciano `#02E3E5` como secundária e limão só como acento eventual. Todas as cores vêm de variáveis de `tokens.css`.
- **RF-23 — Tipografia.** Montserrat para títulos, rótulos e botões; Open Sans para textos, campos e cards. As fontes funcionam sem internet (PA-20).
- **RF-24 — Cabeçalho no estilo do site.** Faixa roxa no topo, com o **logotipo oficial da LODE** (D-056) à esquerda, seguido de um divisor vertical fino em branco (opacidade 0,4) e da palavra "MANUTENÇÕES" em Montserrat 600, branco. À direita, o botão "Novo equipamento" no estilo de botão sobre roxo (contorno ciano).
- **RF-32 — Logotipo oficial.** O logotipo é usado a partir dos arquivos oficiais do site da LODE, sem redesenhar, recortar, recolorir nem distorcer:
  | Arquivo no projeto | Origem oficial | Uso |
  |---|---|---|
  | `frontend/src/assets/marca/logo-lode-fundo-roxo.png` | https://www.lode.com.br/_src/assets/img/logo-bg-primary.png (415 × 300 px, PNG, ~11,7 KB) | cabeçalho roxo |
  | `frontend/src/assets/marca/logo-lode-fundo-ciano.png` | https://www.lode.com.br/_src/assets/img/logo-bg-secondary.png (415 × 300 px, PNG, ~12,5 KB) | reservado (fundos ciano) |

  Altura no cabeçalho: 56 px, mantendo a proporção (o site usa 72 a 90 px). Texto alternativo: "LODE — We Love Code". O agente baixa os arquivos dessas URLs; se não conseguir, **para e pede os arquivos ao usuário**. Nunca desenha um logotipo no lugar.
- **RF-25 — Área de trabalho clara.** Abaixo do cabeçalho, fundo lavanda bem claro, com os cards brancos (PA-21).
- **RF-26 — Cores de status harmonizadas.** Mantêm o significado da SPEC-03 (verde, âmbar, vermelho; cinza para desativado), ajustadas para combinar com o roxo e atingir contraste AA. O ciano **não** é usado em status, para não ser confundido com "Operacional".
- **RF-27 — Selo no estilo LODE.** O estilo de pílula com maiúsculas espaçadas é usado no selo "Desativado" (D-063). O slogan da empresa não é copiado (PA-19).
- **RF-28 — Carregamento no conceito da marca.** O indicador de carregamento é um arco ciano incompleto girando (como um "loading"), inspirado nas letras do logotipo. Vale para a primeira carga e para a busca (ADR-0010). Quem prefere menos movimento (`prefers-reduced-motion`) vê o arco parado e o texto "Carregando…".
- **RF-29 — Linhas paralelas como decoração.** O cabeçalho tem, ao fundo e à direita, um desenho de 2 a 3 arcos paralelos finos em ciano e limão, com baixa opacidade, no estilo dos posts. É só decoração: não leva texto e é ignorado por leitores de tela.
- **RF-30 — Estados vazios no estilo "hello".** As telas vazias ("Nenhum equipamento cadastrado", "Nenhum equipamento desativado", filtro sem resultado) mostram uma palavra curta, enorme, em minúsculas e roxo (ex.: "opa"), com um ponto de exclamação limão, e embaixo a mensagem da SPEC-03 e o botão, quando houver.
- **RF-31 — Título da tela.** O título da área de trabalho é "Equipamentos", em Montserrat 700, roxo (D-063).
- **RF-34 — Movimento padronizado (D-068).** Todas as animações usam as durações e a curva dos tokens:
  - os cards surgem de baixo para cima, em sequência, quando entram na tela ao rolar a página e a cada resultado de busca ou filtro (D-069);
  - os botões têm o mesmo comportamento em todo o projeto: ao passar o mouse, o fundo é preenchido, o botão sobe de leve e o ícone cresce; ao clicar, o botão encolhe de leve;
  - as janelas surgem e somem suavemente;
  - as listas de opções e o calendário descem suavemente; a opção sob o mouse ganha fundo lilás, texto roxo e avança de leve.

  Com `prefers-reduced-motion`, as durações viram zero e tudo aparece na hora.
- **RF-35 — Ícone da aba (D-067).** Uma gota branca sobre um quadrado roxo arredondado. É um ícone do tema do projeto (água), não um logotipo, e por isso não contraria a RF-32. É o único arquivo com cores fora de `tokens.css`, porque a aba não lê variáveis CSS.
- **RF-36 — Calendário da data de instalação (D-070).** O campo aceita digitação e tem um botão que abre um calendário no estilo da tela: mês e ano no topo, setas para trocar de mês e de ano, dia de hoje contornado e dia escolhido em roxo. Data futura continua sendo recusada pelo servidor (RN-04, P-04).
- **RNF-03 — Contraste.** Todo texto atinge contraste mínimo de 4,5:1 (WCAG AA). O ciano nunca é cor de texto sobre fundo branco (contraste 1,6:1).
- **RNF-04 — Uma fonte de verdade.** Nenhum componente usa cor, fonte, raio ou sombra fora dos tokens.

## Tokens (valores para `src/assets/tokens.css`)
| Token | Valor | Uso | Contraste conferido |
|---|---|---|---|
| `--cor-primaria` | `#820AD1` | cabeçalho, botão principal, foco, seletor ativo | branco sobre ele: 7,2:1 |
| `--cor-primaria-escura` | `#5E0799` | botão principal ao passar o mouse | branco sobre ele: 10,7:1 |
| `--cor-secundaria` | `#02E3E5` | bordas de botão no cabeçalho, detalhes `< / >` | roxo sobre ele: 4,5:1 |
| `--cor-acento` | `#D8E018` | exclamação dos estados vazios, linhas decorativas (nunca texto pequeno) | — |
| `--cor-fundo` | `#F6F3FA` | área de trabalho | — |
| `--cor-superficie` | `#FFFFFF` | cards, janelas, campos | — |
| `--cor-texto` | `#1B1B1F` | texto principal | 15,6:1 sobre o fundo |
| `--cor-texto-suave` | `#5C5966` | textos secundários (tipo, data) | 6,8:1 sobre branco |
| `--cor-realce` | `#F0E3FA` | opção ou dia sob o mouse | `--cor-primaria` sobre ele: acima de 4,5:1 |
| `--cor-borda` | `#E3DDEB` | bordas de cards e campos | — |
| `--status-operacional` / `-fundo` | `#1E7B34` / `#E6F4EA` | Operacional | texto 4,7:1 |
| `--status-manutencao` / `-fundo` / `-texto` | `#D98E00` / `#FFF3D6` / `#8A5300` | Manutenção Necessária | texto 5,7:1 |
| `--status-critico` / `-fundo` | `#B42318` / `#FDECEA` | Crítico e ações de perigo | texto 5,8:1 |
| `--status-desativado` / `-fundo` | `#5E5E5E` / `#EFEFEF` | card desativado | texto 5,6:1 |
| `--fonte-titulo` | `"Montserrat", sans-serif` | títulos, botões, selos | — |
| `--fonte-texto` | `"Open Sans", sans-serif` | textos e campos | — |
| `--raio-botao` | `8px` | botões e campos (igual ao site) | — |
| `--raio-card` | `12px` | cards e janelas | — |
| `--raio-pilula` | `16px` | selos de status e selo "Desativado" (igual ao site) | — |
| `--sombra-card` | `0 2px 8px rgba(130, 10, 209, 0.08)` | cards | — |
| `--sombra-card-destaque` | `0 8px 24px rgba(130, 10, 209, 0.16)` | card sob o mouse, listas de opções | — |
| `--duracao-rapida`, `--duracao-media`, `--duracao-lenta` | `150ms`, `250ms`, `450ms` | botões e campos; janelas e listas; surgimento dos cards | — |
| `--atraso-cascata` | `70ms` | intervalo entre um card e o próximo | — |
| `--curva` | `cubic-bezier(0.2, 0.8, 0.2, 1)` | todas as animações | — |
| `--espaco-1` a `--espaco-6` | `4, 8, 12, 16, 24, 32 px` | espaçamentos | — |

## Componentes
| Componente | Aparência |
|---|---|
| Cabeçalho | faixa `--cor-primaria`; logotipo oficial (RF-32) + divisor + "manutenções"; botão "Novo equipamento" com contorno 2 px `--cor-secundaria`, texto branco, raio 8 px |
| Botão principal (fora do cabeçalho) | fundo `--cor-primaria`, texto branco Montserrat 600 14 px; ao passar o mouse, `--cor-primaria-escura` |
| Botão secundário | fundo branco, contorno 2 px `--cor-primaria`, texto `--cor-primaria` |
| Botão de perigo ("Excluir" e confirmação) | contorno e texto `--status-critico`; na confirmação, fundo `--status-critico` e texto branco |
| Card | fundo branco, contorno de 1 px `--cor-borda`, raio 12 px, `--sombra-card` (`--sombra-card-destaque` sob o mouse), 32 px entre os cards, faixa de 4 px à esquerda na cor do status; nome em Montserrat 600; tipo e data em `--cor-texto-suave` |
| Selo de status | pílula com fundo `--status-*-fundo` e texto na cor forte do status, Montserrat 600 12 px |
| Card desativado | fundo `--status-desativado-fundo`, faixa cinza, selo "DESATIVADO" em pílula, botão "Reativar" secundário |
| Campo de busca | fundo branco, borda `--cor-borda`, raio 8 px; ao receber foco, borda `--cor-primaria` |
| Lista de opções | fundo branco, contorno `--cor-borda`, raio 8 px; a opção sob o mouse fica em `--cor-realce` com texto `--cor-primaria`; status com um ponto na cor dele. Em navegadores sem suporte a `appearance: base-select`, aparece a lista padrão do sistema |
| Seletor Ativos/Desativados | dois botões colados; o selecionado com fundo `--cor-primaria` e texto branco |
| Janela do formulário | fundo branco, raio 12 px, título Montserrat 700, botões principal e secundário |
| Mensagens (sucesso/erro) | faixa no canto da tela com as cores de status (sucesso = verde, erro = vermelho) |
| Indicador de carregamento | arco ciano de 3/4 de volta, espessura 4 px, 32 px na carga inicial e 16 px dentro do campo de busca; gira em 1 s |
| Estado vazio | palavra em Montserrat 700, 64 px, minúsculas, `--cor-primaria`, com "!" em `--cor-acento`; mensagem em Open Sans abaixo |
| Decoração do cabeçalho | 3 arcos concêntricos de 2 px em `--cor-secundaria` e `--cor-acento`, opacidade 0,35, cortados pela borda direita da faixa roxa |

## Critérios de aceite
- **CA-06.1** — Dada a tela aberta, quando vista, então o cabeçalho é roxo `#820AD1` com o logotipo oficial da LODE sem alterações, e os títulos usam Montserrat.
- **CA-06.2** — Dado um card "Crítico", quando exibido, então tem faixa e selo vermelhos `#B42318`, com o texto "Crítico".
- **CA-06.3** — Dado o código do front-end, quando procurado por cores em hexadecimal fora de `tokens.css`, então nenhuma é encontrada.
- **CA-06.4** — Dado qualquer texto da tela, quando medido, então o contraste é de pelo menos 4,5:1.
- **CA-06.5** — Dado o computador sem internet, quando a tela abrir pelo Docker, então as fontes Montserrat e Open Sans aparecem corretamente.
- **CA-06.6** — Dada uma busca em andamento, quando vista, então aparece o arco ciano girando; com `prefers-reduced-motion`, o arco fica parado.
- **CA-06.7** — Dada a lista sem equipamentos, quando vista, então aparece a palavra grande em minúsculas com a exclamação limão, a mensagem da SPEC-03 e o botão de cadastrar.
- **CA-06.8** — Dada uma lista maior que a tela, quando a página for rolada, então os cards surgem à medida que entram na tela; com `prefers-reduced-motion`, já aparecem prontos.
- **CA-06.9** — Dada a lista na tela, quando uma busca por nome trouxer o resultado, então os cards encontrados surgem em sequência e o foco continua no campo de busca.
- **CA-06.10** — Dado o formulário aberto, quando um dia for escolhido no calendário, então o campo mostra a data, o calendário fecha e a janela continua aberta.

## Fora do escopo
- Modo escuro.
- Animações além das descritas na RF-34.
- Fotos do espaço da empresa e ilustrações do site.
- Fundo da tela inteira em ciano (como nos posts): fica para peças de divulgação, não para uma tela de uso contínuo.

## Perguntas (todas resolvidas)
- **PA-18 — Logotipo. Resolvida (D-056): usar o logotipo oficial (RF-32).** Pergunta original: usar o logotipo real da LODE? *Proposta: não. Usar uma marca só em texto, "lode manutenções", em Montserrat 700 branco, com o símbolo `</>` em ciano. O logotipo é marca registrada da empresa, e o teste fala de uma empresa fictícia, "Lode Manutenções". A marca em texto lembra a LODE sem parecer um produto oficial dela.*
- **PA-19 — Slogan. Aprovada (D-050).** Usar "We Love Code" na tela? *Proposta: não copiar o slogan. Reaproveitar só o estilo do selo (pílula ciano com maiúsculas espaçadas) nos rótulos de seção.*
- **PA-20 — Fontes. Aprovada (D-051).** Como carregar Montserrat e Open Sans? *Proposta: pacotes npm `@fontsource` (as fontes vão junto com o build e funcionam sem internet no Docker). Alternativa: link do Google Fonts (depende de internet).*
- **PA-21 — Fundo. Aprovada (D-052).** Cabeçalho roxo + área clara lavanda, ou a tela toda roxa com cards brancos (mais parecida com o topo do site)? *Proposta: cabeçalho roxo + área clara. A tela toda roxa cansa em uso contínuo e briga com as cores de status.*
- **PA-22 — Cores de status. Aprovada (D-053).** Aceitar os tons ajustados da tabela de tokens? *Proposta: sim. Mantêm o significado da SPEC-03 e passam no contraste AA.*
- **PA-23 — Ícones. Aprovada (D-054).** Usar Font Awesome Free (a mesma família do site) para busca, editar, excluir, reativar e adicionar? *Proposta: sim, via pacote npm, só com os ícones usados.*

## Histórico de decisões
- 17/12/2026 — Rascunho criado a partir da análise do site da LODE (D-044).
- 17/12/2026 — v0.2: referências do Instagram incorporadas (RF-28 a RF-31); PA-19 a PA-23 aprovadas (D-050 a D-054); PA-18 em esclarecimento.
- 17/12/2026 — v1.0: aprovada. RF-28 a RF-31 aprovados (D-055); logotipo oficial da LODE no cabeçalho (D-056, RF-32).
- 17/12/2026 — v1.1: rótulo de seção retirado e título "Equipamentos" com inicial maiúscula (RF-27, RF-31, D-063).
- 17/12/2026 — v1.2: RF-34 e RF-35, "MANUTENÇÕES" no cabeçalho, cards com contorno e mais espaço, listas de opções (D-067, D-068).
- 17/12/2026 — v1.3: RF-36, CA-06.9 e CA-06.10; realce das opções e surgimento dos cards na busca (D-069, D-070).
