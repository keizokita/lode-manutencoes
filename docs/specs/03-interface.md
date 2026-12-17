# SPEC-03 — Interface de equipamentos

**Status:** Aprovada · **Versão:** 1.3 · **Data:** 16/12/2026
**Origem no teste:** Atividade 2
**Ordem:** 4ª de 6 · **Depende de:** SPEC-00, SPEC-01, SPEC-02

## Contexto e objetivo
Uma tela única e reativa que consome a API (SPEC-02) para mostrar os equipamentos, destacar o status de cada um e permitir as operações.

## Requisitos
- **RF-07 — Listagem em cards (D-017).** Mostrar os equipamentos em cards com nome, tipo, data de instalação (dd/mm/aaaa) e status, usando os textos de exibição da SPEC-02. Ao abrir a tela, mostra só os ativos.
- **RF-08 — Cor por status.** Cada status tem uma cor própria (tabela abaixo). O nome do status também aparece em texto (RNF-01).
- **RF-09 — Filtro por nome em tempo real (D-018).** Um campo de busca filtra a lista a cada tecla digitada, sem botão. Encontra o termo em qualquer parte do nome e ignora maiúsculas e acentos. Funciona nas duas visões (ativos e desativados). A lista se atualiza logo depois que a pessoa para de digitar. Onde e como o filtro roda está na ADR-0010.
- **RF-10 — Cadastro e edição (D-019).** Formulário numa janela sobre a lista, com nome, tipo, data de instalação e status. O campo status só aparece no cadastro (RN-08). Erros de validação aparecem junto ao campo correspondente.
- **RF-11 — Alteração de status.** Cada card ativo permite trocar o status diretamente, sem abrir o formulário. O status atual não aparece como opção de troca.
- **RF-12 — Exclusão.** O botão se chama "Excluir" e pede confirmação ("Desativar este equipamento? Ele sairá da lista de ativos e poderá ser reativado depois."). Confirmado, o card some da visão de ativos (RN-09).
- **RF-18 — Filtro de situação (D-027).** Um seletor com duas opções, "Ativos" (padrão) e "Desativados", troca a visão da lista. O filtro por nome continua aplicado ao trocar de visão.
- **RF-33 — Filtro por status (D-066).** Uma lista com "Todos os status" (padrão) e os três status mostra só os cards do status escolhido. Combina com o filtro por nome e com a situação, e busca na hora.
- **RF-21 — Filtros no endereço (D-048).** Os filtros de nome, de situação e de status aparecem no endereço da página. Recarregar a página ou abrir o link mantém os mesmos filtros.
- **RF-19 — Card desativado (D-027).** Na visão "Desativados", o card aparece acinzentado, com a etiqueta "Desativado", e mostra o status em texto. A única ação disponível é "Reativar", sem confirmação. Reativado, o card some da visão de desativados e aparece de novo na de ativos (RN-11).
- **RNF-01 — Acessibilidade.** Status identificado por cor **e** texto.
- **RNF-02 — Retorno ao usuário.** Toda ação mostra uma mensagem de sucesso ou erro. Mensagens de erro da API (ex.: 409 de nome repetido) são exibidas ao usuário.

## Cores por status
| Status | Cor |
|---|---|
| Operacional | Verde |
| Manutenção Necessária | Amarelo (âmbar) |
| Crítico | Vermelho |

Cards desativados ficam em cinza, independentemente do status (RF-19).

## Estados da tela
| Estado | O que aparece |
|---|---|
| Carregando | Indicador de carregamento no lugar da lista |
| Sem equipamentos ativos | "Nenhum equipamento cadastrado" + botão de cadastrar |
| Sem equipamentos desativados | "Nenhum equipamento desativado" |
| Filtro sem resultado | "Nenhum equipamento encontrado para '<termo>'". Com filtro de status, o nome do status entra como termo (ex.: 'bomba' e 'Crítico') |
| Erro de conexão | "Não foi possível carregar os equipamentos" + botão "Tentar novamente" |

## Critérios de aceite
- **CA-03.1** — Dados equipamentos ativos cadastrados, quando a tela abrir, então todos aparecem em cards com nome, tipo, data e status, e nenhum desativado aparece.
- **CA-03.2** — Dado um equipamento "Crítico", quando exibido, então seu status aparece em vermelho e com o texto "Crítico".
- **CA-03.3** — Dados "Bomba submersa" e "Painel solar", quando o usuário digitar "bom", então só "Bomba submersa" fica visível, sem clicar em nada.
- **CA-03.4** — Dado o filtro "BOMBA" ou "bómba", quando aplicado, então "Bomba submersa" aparece.
- **CA-03.5** — Dado um filtro preenchido, quando o usuário apagar o texto, então a lista completa da visão atual volta.
- **CA-03.6** — Dado o formulário sem nome, quando o usuário salvar, então aparece "O nome é obrigatório" junto ao campo.
- **CA-03.7** — Dado um card "Operacional", quando o usuário trocar para "Crítico", então a cor muda para vermelho sem recarregar a página.
- **CA-03.8** — Dada uma exclusão, quando o usuário cancelar a confirmação, então nada muda.
- **CA-03.9** — Dada uma exclusão confirmada, quando concluída, então o card some da visão de ativos.
- **CA-03.10** — Dado um nome já usado, quando o usuário salvar o formulário, então aparece "Já existe um equipamento ativo com este nome".
- **CA-03.11** — Dada a API fora do ar, quando a tela abrir, então aparece a mensagem de erro com o botão "Tentar novamente".
- **CA-03.12** — Dado o seletor em "Desativados", quando a lista carregar, então só aparecem cards cinza com a etiqueta "Desativado" e o botão "Reativar", sem as demais ações.
- **CA-03.13** — Dado um card desativado, quando o usuário clicar em "Reativar", então o card some da visão de desativados e aparece na de ativos com o status de antes.
- **CA-03.14** — Dado um desativado cujo nome está em uso por um ativo, quando o usuário clicar em "Reativar", então aparece "Já existe um equipamento ativo com este nome" e nada muda.
- **CA-03.15** — Dado o seletor em "Desativados" e o filtro "bom", quando aplicado, então só aparecem os desativados com "bom" no nome.
- **CA-03.16** — Dados o seletor em "Desativados" e o filtro "bom", quando o usuário recarregar a página, então a tela volta com os mesmos dois filtros aplicados.
- **CA-03.17** — Dados equipamentos com status diferentes, quando o usuário escolher "Crítico" no filtro de status, então só os críticos aparecem, e recarregar a página mantém o filtro.

## Histórico de decisões
- 16/12/2026 — D-017, D-018, D-019, D-025, D-026 incorporadas.
- 16/12/2026 — v1.1: RF-18 e RF-19 criadas (D-027).
- 17/12/2026 — v1.2: RF-21 e CA-03.16 criadas; filtro por nome definido na ADR-0010 (D-048).
- 17/12/2026 — v1.3: RF-33 e CA-03.17 criadas (D-066).
