# ADR-0013 — Ferramentas de teste

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-043 · **Pendência resolvida:** —
**Specs relacionadas:** SPEC-04

## Contexto
A SPEC-04 exige JUnit e lista os testes T-01 a T-10.

## Decisão
| Testes | Ferramentas | Sobe o Spring? |
|---|---|---|
| T-01, T-02, T-04, T-05, T-08, T-09 (regras da entidade) | JUnit + AssertJ | Não |
| T-03, T-06, T-07 (service) | JUnit + AssertJ + Mockito (repository simulado) | Não |
| T-10 (opcional, API ponta a ponta) | `@SpringBootTest` + MockMvc + Testcontainers com PostgreSQL 19 | Sim |

- Todos vêm do `spring-boot-starter-test`, exceto o Testcontainers.
- Testes rodam com `./mvnw test`.
- Convenções de nome e descrição da SPEC-04 (o `@DisplayName` cita o critério, ex.: "CA-01.1 — recusa cadastro sem nome").

## Alternativas consideradas
- Banco H2 em memória: comporta-se diferente do PostgreSQL (índice parcial, CHECK), e o teste poderia passar com um banco que não é o de verdade.

## Consequências
**Positivas**
- Testes obrigatórios rodam em milissegundos.
- T-10, se feito, testa o banco real.

**Negativas / cuidados**
- T-10 exige Docker rodando na máquina.
