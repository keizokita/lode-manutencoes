# ADR-0009 — DTOs como records e mapeamento manual

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-039 · **Pendência resolvida:** —
**Specs relacionadas:** SPEC-02

## Contexto
A API recebe e devolve dados diferentes da entidade (ex.: `nome_normalizado` não sai; `ativo` sai mas não entra).

## Decisão
- DTOs como `record` Java: `EquipamentoCadastroRequest`, `EquipamentoEdicaoRequest` (sem `status`, RN-08), `AlteracaoStatusRequest`, `EquipamentoResponse`.
- Conversão manual, com um método estático `EquipamentoResponse.de(Equipamento)`.
- Sem Lombok e sem MapStruct.
- A entidade não é exposta na API em nenhum caso.

## Alternativas consideradas
- Lombok: reduz código, mas esconde construtores e getters; records resolvem os DTOs.
- MapStruct: geração de código para mapear uma entidade só.

## Consequências
**Positivas**
- Código explícito, fácil de ler na apresentação.
- Menos dependências.

**Negativas / cuidados**
- A entidade JPA tem getters escritos à mão (poucos campos).
