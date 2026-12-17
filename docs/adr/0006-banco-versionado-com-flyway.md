# ADR-0006 — Banco versionado com Flyway

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-036 · **Pendência resolvida:** AQ-06
**Specs relacionadas:** SPEC-01

## Contexto
As tabelas precisam ser criadas de forma reproduzível numa máquina limpa (CA-05.4), e a evolução do esquema deve aparecer no histórico do Git.

## Decisão
- Flyway com scripts SQL em `backend/src/main/resources/db/migration` (`V1__cria_tabela_equipamento.sql`, `V2__...`).
- O Hibernate só valida o esquema (`spring.jpa.hibernate.ddl-auto=validate`); nunca cria nem altera tabelas.
- Tipo e status são guardados como texto (os códigos da SPEC-02, ex.: `MANUTENCAO_NECESSARIA`), com `CHECK` no banco limitando aos valores permitidos.

Tabela proposta:
| Coluna | Tipo | Regra |
|---|---|---|
| id | `bigint` gerado (identity) | chave primária |
| nome | `varchar(100)` | não nulo |
| nome_normalizado | `varchar(100)` | não nulo (ADR-0005) |
| tipo | `varchar(20)` | não nulo, `CHECK` |
| data_instalacao | `date` | não nulo |
| status | `varchar(30)` | não nulo, `CHECK` |
| ativo | `boolean` | não nulo, padrão `true` |

## Alternativas consideradas
- Liquibase: mais recursos, mas XML/YAML a mais sem necessidade.
- `ddl-auto=update`: o Hibernate altera o banco sozinho, sem histórico; má prática fora de protótipos.

## Consequências
**Positivas**
- Esquema reproduzível e versionado junto com o código.
- Scripts SQL legíveis na apresentação.

**Negativas / cuidados**
- Toda mudança de esquema exige um novo script; scripts já aplicados nunca são editados.
