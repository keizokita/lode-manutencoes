# ADR-0004 — Validação em duas camadas

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-034 · **Pendência resolvida:** AQ-02
**Specs relacionadas:** SPEC-01 (RN-01 a RN-11), SPEC-02, SPEC-04

## Contexto
A SPEC-02 pede que o erro 400 traga a lista de campos inválidos. A SPEC-04 pede testes unitários de que não se cadastra sem nome e de que a alteração de status funciona.

## Decisão
1. **DTOs de entrada com Bean Validation** (`@NotBlank`, `@Size`, `@NotNull`, `@PastOrPresent`). Geram o 400 com a lista `campos`.
2. **Regras dentro da entidade `Equipamento`**, como garantia final, sem depender do Spring:
   - o construtor e o método de edição recusam nome vazio (RN-01), nome acima de 100 caracteres (RN-02) e data futura (RN-04);
   - `alterarStatus(novoStatus)` aplica a RN-07 (recusa valor nulo ou igual ao atual) e a RN-09 (recusa se desativado);
   - `desativar()` e `reativar()` aplicam a RN-09 e a RN-11.
   Violações lançam exceções próprias de domínio, convertidas em 400 ou 422 pelo tratador global (ADR-0008).
3. **Unicidade do nome no service** (ADR-0005), porque depende de consultar o banco.

Os testes obrigatórios T-01 e T-02 testam a entidade diretamente com JUnit, sem subir o Spring.

## Alternativas consideradas
- Só Bean Validation: a regra ficaria presa à camada web; um uso interno da entidade poderia burlá-la.
- Só na entidade: perderíamos a lista de campos do erro 400 da SPEC-02.

## Consequências
**Positivas**
- T-01 e T-02 são testes unitários de verdade: rápidos e sem infraestrutura.
- A regra de negócio fica no domínio, onde é fácil de achar e explicar.

**Negativas / cuidados**
- Nome obrigatório, tamanho e data aparecem em dois lugares (DTO e entidade). Duplicação pequena e intencional; as mensagens devem ser as mesmas da SPEC-01.
