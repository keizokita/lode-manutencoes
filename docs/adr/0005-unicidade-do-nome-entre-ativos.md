# ADR-0005 — Unicidade do nome entre ativos

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-035 · **Pendência resolvida:** AQ-05
**Specs relacionadas:** SPEC-01 (RN-10, RN-11), SPEC-02 (409)

## Contexto
A RN-10 exige nome único só entre ativos, ignorando maiúsculas, acentos e espaços nas pontas. Uma verificação só no código falha se duas requisições chegarem ao mesmo tempo.

## Decisão
1. Coluna `nome_normalizado` na tabela, calculada no Java sempre que o nome muda: remove espaços nas pontas, passa para minúsculas e remove acentos (`java.text.Normalizer`, forma NFD, removendo as marcas diacríticas). Fica num utilitário único, reutilizado por todos.
2. Índice único parcial no PostgreSQL (criado pelo Flyway, ADR-0006):
   ```sql
   CREATE UNIQUE INDEX uk_equipamento_nome_ativo
       ON equipamento (nome_normalizado) WHERE ativo = true;
   ```
3. O service verifica antes de salvar (cadastro, edição e reativação) e lança a exceção de conflito com a mensagem "Já existe um equipamento ativo com este nome" (409).
4. Se mesmo assim o índice for violado (concorrência), o tratador global também converte o erro do banco em 409.

`nome_normalizado` é um detalhe interno: não aparece na API.

## Alternativas consideradas
- Só no service: falha com duas requisições simultâneas.
- Extensão `unaccent` do PostgreSQL num índice funcional: exige criar uma função imutável extra e deixa a regra de normalização no banco, longe do Java.

## Consequências
**Positivas**
- A garantia vem do banco; a mensagem amigável vem do service.
- A mesma normalização serve para o filtro por nome (ADR-0010).

**Negativas / cuidados**
- Uma coluna a mais, que precisa estar sempre sincronizada com `nome` (resolvido calculando-a dentro da entidade).
