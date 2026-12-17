# ADR-0008 — Tratamento global de erros

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-038 · **Pendência resolvida:** —
**Specs relacionadas:** SPEC-02 (formato de erro)

## Contexto
A SPEC-02 define um formato de erro próprio (`status`, `erro`, `mensagem`, `campos`) e quatro códigos (400, 404, 409, 422).

## Decisão
Um `@RestControllerAdvice` único em `shared/error` converte:
| Origem | Código |
|---|---|
| Erro de Bean Validation, corpo malformado, parâmetro inválido, valor fora da lista | 400 (com `campos` quando houver) |
| Exceção de domínio de dado inválido (RN-01, RN-02, RN-04) | 400 |
| Exceção "não encontrado" | 404 |
| Exceção de conflito de nome e violação do índice único (ADR-0005) | 409 |
| Exceção de regra de negócio (RN-07, RN-09, RN-11) | 422 |
| Qualquer outro erro | 500, com mensagem genérica e sem detalhes internos |

As mensagens são as da SPEC-01, em português.

## Alternativas consideradas
- `ProblemDetail` padrão do Spring (RFC 9457): bom padrão, mas tem outro formato e divergiria da SPEC-02 aprovada.

## Consequências
**Positivas**
- Controllers e services não tratam erro HTTP; só lançam exceções com significado.
- Formato idêntico em todas as operações.

**Negativas / cuidados**
- Formato próprio em vez de um padrão de mercado; justificável por ter sido definido na spec.
