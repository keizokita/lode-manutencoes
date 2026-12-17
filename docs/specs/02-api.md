# SPEC-02 — API de equipamentos

**Status:** Aprovada · **Versão:** 1.2 · **Data:** 16/12/2026
**Origem no teste:** Atividade 1 ("endpoints necessários para a realização do CRUD")
**Ordem:** 3ª de 6 · **Depende de:** SPEC-00, SPEC-01 · **É base para:** SPEC-03

## Contexto e objetivo
Expor as regras do domínio (SPEC-01) para a interface. Esta spec define o contrato: operações, dados de entrada e saída e erros. A forma de documentar o contrato é decidida na arquitetura (AQ-03).

**Não existem outras operações além das listadas.** Não crie endpoints extras.

## Operações
| ID | Operação | Método e caminho | Sucesso | Erros |
|---|---|---|---|---|
| RF-01 | Listar equipamentos | `GET /api/equipamentos` | 200 + lista ordenada por nome | 400 |
| RF-02 | Buscar por id | `GET /api/equipamentos/{id}` | 200 + equipamento | 404 |
| RF-03 | Cadastrar | `POST /api/equipamentos` | 201 + equipamento criado | 400, 409 |
| RF-04 | Editar dados (nome, tipo, data) | `PUT /api/equipamentos/{id}` | 200 + equipamento | 400, 404, 409, 422 |
| RF-05 | Alterar status | `PATCH /api/equipamentos/{id}/status` | 200 + equipamento | 400, 404, 422 |
| RF-06 | Desativar ("excluir") | `DELETE /api/equipamentos/{id}` | 204 sem corpo | 404, 422 |
| RF-17 | Reativar | `PATCH /api/equipamentos/{id}/reativar` | 200 + equipamento | 404, 409, 422 |

Observações:
- **RF-01 — parâmetros opcionais:**
  - `ativo`: `true` (padrão) lista só os ativos; `false` lista só os desativados (D-027). Qualquer outro valor responde 400.
  - `nome`: filtra pelo nome. O termo pode estar em qualquer parte do nome, ignorando maiúsculas e acentos. Se a interface vai usar esse parâmetro ou filtrar no navegador, decide-se na arquitetura (AQ-01).
  - `status`: um dos códigos de status; lista só os equipamentos com ele (D-066). Sem o parâmetro, traz todos. Valor fora da lista responde 400.
  - Os três podem ser combinados: `GET /api/equipamentos?ativo=false&nome=bomba&status=CRITICO`.
- **RF-02** devolve o equipamento esteja ele ativo ou desativado (D-028).
- **404** só acontece para id inexistente (D-028).
- **RF-04, RF-05 e RF-06** respondem 422 se o equipamento estiver desativado (RN-09).
- **RF-04** ignora o campo `status` se ele vier na requisição (RN-08).
- **RF-06** não apaga o registro: marca como desativado (RN-09).
- **RF-17** não tem corpo na requisição. Responde 422 se o equipamento já estiver ativo e 409 se outro ativo tiver o mesmo nome (RN-11).

## Representação dos valores
A API usa códigos fixos. A interface converte para os textos de exibição.

| Tipo (código) | Exibição |
|---|---|
| `BOMBA` | Bomba |
| `PAINEL` | Painel |
| `TUBULACAO` | Tubulação |
| `RESERVATORIO` | Reservatório |
| `VALVULA` | Válvula |
| `FILTRO` | Filtro |
| `HIDROMETRO` | Hidrômetro |
| `SENSOR_NIVEL` | Sensor de Nível |

| Status (código) | Exibição |
|---|---|
| `OPERACIONAL` | Operacional |
| `MANUTENCAO_NECESSARIA` | Manutenção Necessária |
| `CRITICO` | Crítico |

Datas no formato ISO (`AAAA-MM-DD`). O campo `ativo` aparece em todas as respostas que devolvem equipamento (D-028), mas **nunca** é aceito na entrada.

## Exemplos
Cadastrar (RF-03), requisição:
```json
{
  "nome": "Bomba submersa poço 3",
  "tipo": "BOMBA",
  "dataInstalacao": "2024-03-15",
  "status": "OPERACIONAL"
}
```
Resposta 201 (mesmo formato em RF-01, RF-02, RF-04, RF-05 e RF-17):
```json
{
  "id": 1,
  "nome": "Bomba submersa poço 3",
  "tipo": "BOMBA",
  "dataInstalacao": "2024-03-15",
  "status": "OPERACIONAL",
  "ativo": true
}
```

Editar (RF-04), requisição:
```json
{
  "nome": "Bomba submersa poço 3A",
  "tipo": "BOMBA",
  "dataInstalacao": "2024-03-15"
}
```

Alterar status (RF-05), requisição:
```json
{ "status": "CRITICO" }
```

## Formato de erro (igual para todas as operações)
```json
{
  "status": 400,
  "erro": "Dados inválidos",
  "mensagem": "Um ou mais campos estão inválidos",
  "campos": [
    { "campo": "nome", "mensagem": "O nome é obrigatório" }
  ]
}
```
`campos` só aparece em erros 400 de validação. Nos outros códigos, vem vazio ou ausente; a explicação fica em `mensagem`, usando os textos da SPEC-01.

| Código | `erro` | Quando |
|---|---|---|
| 400 | Dados inválidos | Entrada inválida (RN-01 a RN-05), parâmetro inválido ou corpo malformado |
| 404 | Não encontrado | Id inexistente |
| 409 | Conflito | Nome já usado por outro equipamento ativo, no cadastro, na edição ou na reativação (RN-10, RN-11) |
| 422 | Regra de negócio violada | Novo status igual ao atual (RN-07) · alteração de equipamento desativado (RN-09) · reativação de equipamento já ativo (RN-11) |

## Critérios de aceite
- **CA-02.1** — Dado um cadastro válido, quando enviado, então a resposta é 201 com o id gerado e `ativo: true`.
- **CA-02.2** — Dado um cadastro sem nome, quando enviado, então a resposta é 400 e `campos` contém `nome`.
- **CA-02.3** — Dado um id inexistente, quando RF-02, RF-04, RF-05, RF-06 ou RF-17 forem chamados, então a resposta é 404.
- **CA-02.4** — Dado um equipamento "Crítico", quando o status for alterado para `CRITICO`, então a resposta é 422 e o status não muda.
- **CA-02.5** — Dado um status fora da lista em RF-05, quando enviado, então a resposta é 400.
- **CA-02.6** — Dada uma edição (RF-04) que inclua o campo `status`, quando enviada, então o campo é ignorado e o status não muda.
- **CA-02.7** — Dado um nome já usado por equipamento ativo, quando RF-03 ou RF-04 forem chamados com ele, então a resposta é 409.
- **CA-02.8** — Dado um equipamento desativado por RF-06, quando RF-01 for chamado sem parâmetros, então ele não aparece na lista.
- **CA-02.9** — Dados equipamentos ativos e desativados, quando RF-01 for chamado com `ativo=false`, então só os desativados aparecem.
- **CA-02.10** — Dado um equipamento desativado, quando RF-04, RF-05 ou RF-06 forem chamados, então a resposta é 422 e nada muda.
- **CA-02.11** — Dado um equipamento desativado sem conflito de nome, quando RF-17 for chamado, então a resposta é 200 com `ativo: true` e o status de antes.
- **CA-02.12** — Dado um equipamento desativado cujo nome está em uso por outro ativo, quando RF-17 for chamado, então a resposta é 409.
- **CA-02.13** — Dado um equipamento ativo, quando RF-17 for chamado, então a resposta é 422.
- **CA-02.14** — Dados equipamentos com status diferentes, quando RF-01 for chamado com `status=CRITICO`, então só os críticos aparecem, e os outros filtros continuam valendo.

## Casos de borda
- Lista vazia retorna 200 com `[]`.

## Histórico de decisões
- 16/12/2026 — D-010, D-015, D-016, D-025, D-026 incorporadas.
- 16/12/2026 — v1.1: parâmetro `ativo` em RF-01, nova RF-17, campo `ativo` nas respostas, 422 para alterações em desativados (D-027, D-028, D-029).
- 17/12/2026 — v1.2: cinco tipos novos (D-065) e parâmetro `status` em RF-01 (D-066).
