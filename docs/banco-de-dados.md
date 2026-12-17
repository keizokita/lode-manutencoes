# Banco de dados

Para quem vai avaliar: como os dados são guardados e como abrir o banco.

![Modelo do banco](imagens/modelo-banco.png)

> A imagem mostra a primeira migração. Depois dela, a [V2](../backend/src/main/resources/db/migration/V2__amplia_tipos_de_equipamento.sql) ampliou a lista de tipos de 3 para 8 (D-065). O restante continua igual.

## O modelo em texto
Gerado a partir das migrações [V1](../backend/src/main/resources/db/migration/V1__cria_tabela_equipamento.sql) e V2. Há uma única tabela no domínio, sem relacionamentos.

```mermaid
erDiagram
    equipamento {
        bigint id PK "gerado pelo banco"
        varchar(100) nome "não nulo"
        varchar(100) nome_normalizado UK "não nulo, único entre ativos"
        varchar(20) tipo "não nulo, CHECK com 8 valores"
        date data_instalacao "não nulo"
        varchar(30) status "não nulo, CHECK com 3 valores"
        boolean ativo "não nulo, padrão true"
    }
```

## Dicionário de dados
| Coluna | Tipo | Regra | Origem |
|---|---|---|---|
| `id` | `bigint` | Chave primária, gerada pelo banco | ADR-0006 |
| `nome` | `varchar(100)` | Obrigatório, até 100 caracteres | RN-01, RN-02 |
| `nome_normalizado` | `varchar(100)` | Nome em minúsculas e sem acentos, usado na busca e na unicidade. Nunca aparece na API | RN-10, ADR-0005 |
| `tipo` | `varchar(20)` | `BOMBA`, `PAINEL`, `TUBULACAO`, `RESERVATORIO`, `VALVULA`, `FILTRO`, `HIDROMETRO` ou `SENSOR_NIVEL` | RN-03, D-065 |
| `data_instalacao` | `date` | Obrigatória. A regra de não ser futura é conferida na aplicação | RN-04 |
| `status` | `varchar(30)` | `OPERACIONAL`, `MANUTENCAO_NECESSARIA` ou `CRITICO` | RN-05 |
| `ativo` | `boolean` | `false` = desativado. "Excluir" só muda este campo | RN-09 |

O índice único parcial `uk_equipamento_nome_ativo` impede dois equipamentos **ativos** com o mesmo nome, mesmo em cadastros simultâneos (RN-10).

## Como acessar
Com o projeto no ar (`docker compose up`), na raiz do repositório:

```bash
docker compose exec db psql -U lode -d manutencoes
```

Para sair, digite `\q`.

**DBeaver ou IntelliJ:** crie uma conexão PostgreSQL com estes dados, que são só de desenvolvimento:

| Campo | Valor |
|---|---|
| Host | `localhost` |
| Porta | `5432` |
| Banco | `manutencoes` |
| Usuário | `lode` |
| Senha | `lode` |
| URL JDBC | `jdbc:postgresql://localhost:5432/manutencoes` |

Se você definiu `DB_PORT`, `DB_NAME`, `DB_USER` ou `DB_PASSWORD` no ambiente ou num `.env`, use os seus valores.

## Consultas úteis
```sql
-- Equipamentos ativos
SELECT id, nome, tipo, status, data_instalacao FROM equipamento WHERE ativo ORDER BY nome_normalizado;

-- Equipamentos desativados
SELECT id, nome, tipo, status FROM equipamento WHERE NOT ativo ORDER BY nome_normalizado;

-- Quantos ativos em cada status
SELECT status, count(*) FROM equipamento WHERE ativo GROUP BY status ORDER BY status;

-- O índice que garante o nome único entre ativos
SELECT indexname, indexdef FROM pg_indexes WHERE tablename = 'equipamento';

-- Migrações aplicadas pelo Flyway
SELECT version, description, installed_on, success FROM flyway_schema_history ORDER BY installed_rank;
```
