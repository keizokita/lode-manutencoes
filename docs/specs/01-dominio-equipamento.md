# SPEC-01 — Domínio: Equipamento

**Status:** Aprovada · **Versão:** 1.2 · **Data:** 16/12/2026
**Origem no teste:** Atividade 1 (estrutura de dados) e Atividade 3 (regras testadas)
**Ordem:** 2ª de 6 · **Depende de:** SPEC-00 · **É base para:** SPEC-02, SPEC-03, SPEC-04

## Contexto e objetivo
O Equipamento é a única entidade do sistema. Esta spec define seus campos, os valores permitidos e as regras de negócio.

## Campos
| Campo | Descrição | Obrigatório | Regras |
|---|---|---|---|
| id | Identificador único | Gerado pelo sistema | Não é informado pelo usuário e nunca muda |
| nome | Nome do equipamento | Sim | RN-01, RN-02, RN-10 |
| tipo | Categoria do equipamento | Sim | RN-03 |
| dataInstalacao | Data em que foi instalado | Sim | RN-04 |
| status | Condição atual do equipamento | Sim | RN-05, RN-06, RN-07, RN-08 |
| ativo | Se o equipamento ainda está em uso | Gerado pelo sistema | RN-09, RN-11. Começa como "sim". Não é informado pelo usuário: muda só pelas operações de desativar e reativar |

**Não existem outros campos.** Não adicione campos que não estejam nesta tabela.

## Valores permitidos (D-008, D-065)
Listas fechadas. Não existem outros valores.

| Tipo |
|---|
| Bomba |
| Painel |
| Tubulação |
| Reservatório |
| Válvula |
| Filtro |
| Hidrômetro |
| Sensor de Nível |

| Status | Significado |
|---|---|
| Operacional | Funcionando normalmente |
| Manutenção Necessária | Precisa de manutenção, mas ainda funciona |
| Crítico | Falha grave ou risco; exige ação imediata |

"Desativado" **não** é um status. É o valor "não" do campo `ativo` (D-025).

## Regras de negócio
- **RN-01 — Nome obrigatório.** Um equipamento não pode ser cadastrado nem editado sem nome. Nome ausente, vazio ou só com espaços conta como "sem nome".
- **RN-02 — Formato do nome.** Espaços no início e no fim são removidos antes de salvar. Depois disso, o nome tem no máximo 100 caracteres (D-012).
- **RN-03 — Tipo válido.** O tipo deve ser um dos valores da lista fechada.
- **RN-04 — Data de instalação.** É obrigatória e não pode estar no futuro. A data de hoje é aceita (D-011).
- **RN-05 — Status válido.** O status deve ser um dos valores da lista fechada.
- **RN-06 — Status inicial.** No cadastro, o status pode ser informado. Se não for, assume "Operacional" (D-013).
- **RN-07 — Alteração de status (D-009).** O status pode ir de qualquer valor para qualquer outro. A alteração é recusada se o novo valor não existir na lista ou se for igual ao status atual.
- **RN-08 — Status muda só pela operação própria (D-014).** A edição dos dados (nome, tipo, data) nunca altera o status, mesmo que um status seja enviado junto. Para mudar o status, só a operação de alteração de status, que aplica a RN-07.
- **RN-09 — Desativação (D-025, D-028).** "Excluir" não apaga o registro: marca `ativo` como "não". O status fica como estava. Um equipamento desativado:
  - não aparece na listagem padrão, só na consulta de desativados;
  - pode ser consultado pelo id;
  - não pode ser editado, ter o status alterado nem ser desativado de novo. Essas tentativas são recusadas com a mensagem "Equipamento desativado não pode ser alterado";
  - pode ser reativado (RN-11).
- **RN-11 — Reativação (D-027, D-029).** Reativar marca `ativo` como "sim". O status volta como estava antes da desativação. A reativação é recusada:
  - se o equipamento já estiver ativo, com a mensagem "O equipamento já está ativo";
  - se outro equipamento ativo tiver o mesmo nome (RN-10), com a mensagem "Já existe um equipamento ativo com este nome".
- **RN-10 — Nome único entre ativos (D-026).** Dois equipamentos **ativos** não podem ter o mesmo nome. Para comparar, ignoram-se maiúsculas/minúsculas, acentos e espaços nas pontas ("Bomba 1", "bomba 1" e " Bómba 1 " são o mesmo nome). Equipamentos desativados não entram na comparação. Na edição, o equipamento não conflita consigo mesmo. O nome é salvo como foi digitado, só sem os espaços nas pontas.

## Critérios de aceite
- **CA-01.1** — Dado um cadastro sem nome (ausente, vazio ou só espaços), quando for enviado, então é recusado com a mensagem "O nome é obrigatório" e nada é salvo.
- **CA-01.2** — Dado um cadastro com nome, tipo, data e status válidos, quando for enviado, então o equipamento é salvo, ativo, e recebe um id.
- **CA-01.3** — Dado um tipo ou status fora da lista, quando o cadastro for enviado, então é recusado e informa os valores aceitos.
- **CA-01.4** — Dada uma data de instalação no futuro, quando o cadastro for enviado, então é recusado.
- **CA-01.5** — Dado um equipamento "Operacional", quando o status for alterado para "Crítico", então o status passa a ser "Crítico".
- **CA-01.6** — Dado um equipamento "Crítico", quando o status for alterado para "Crítico", então a alteração é recusada e o status continua "Crítico".
- **CA-01.7** — Dado um equipamento qualquer, quando o status for alterado para um valor fora da lista, então a alteração é recusada e o status não muda.
- **CA-01.8** — Dado um equipamento "Manutenção Necessária", quando nome, tipo ou data forem editados, então o status continua "Manutenção Necessária".
- **CA-01.9** — Dado um cadastro sem status, quando for enviado, então o equipamento é salvo como "Operacional".
- **CA-01.10** — Dado um equipamento ativo "Bomba 1", quando outro for cadastrado como "bomba 1", então o cadastro é recusado com a mensagem "Já existe um equipamento ativo com este nome".
- **CA-01.11** — Dado um equipamento "Bomba 1" desativado, quando outro for cadastrado como "Bomba 1", então o cadastro é aceito.
- **CA-01.12** — Dado um equipamento ativo "Bomba 1", quando ele próprio for editado mantendo o nome "Bomba 1", então a edição é aceita.
- **CA-01.13** — Dado um equipamento ativo, quando for excluído, então ele deixa de aparecer na listagem padrão, continua salvo com `ativo` = "não" e seu status não muda.
- **CA-01.14** — Dado um equipamento desativado, quando alguém tentar editá-lo, alterar o status ou excluí-lo de novo, então a tentativa é recusada com "Equipamento desativado não pode ser alterado" e nada muda.
- **CA-01.15** — Dado um equipamento desativado com status "Crítico", quando for reativado, então volta a ativo, aparece na listagem padrão e continua "Crítico".
- **CA-01.16** — Dado "Bomba 1" desativado e outro "Bomba 1" ativo, quando o desativado for reativado, então a reativação é recusada com "Já existe um equipamento ativo com este nome".
- **CA-01.17** — Dado um equipamento ativo, quando alguém tentar reativá-lo, então a tentativa é recusada com "O equipamento já está ativo".
- **CA-01.18** — Dados equipamentos ativos e desativados, quando a consulta de desativados for feita, então só os desativados aparecem.

## Casos de borda
- Nome com 100 caracteres (após remover espaços das pontas) é aceito; com 101 é recusado.
- Data de instalação igual a hoje é aceita.

## Histórico de decisões
- 16/12/2026 — D-008, D-009, D-011, D-012, D-013, D-014, D-025, D-026 incorporadas.
- 16/12/2026 — v1.1: RN-09 revista e RN-11 criada (D-027, D-028, D-029).
- 17/12/2026 — v1.2: cinco tipos novos (D-065).
