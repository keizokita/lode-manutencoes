# ADR-0012 — Execução com Docker Compose

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-042 · **Pendência resolvida:** AQ-07
**Specs relacionadas:** SPEC-05 (CA-05.4)

## Contexto
O avaliador precisa subir o sistema numa máquina limpa seguindo o README.

## Decisão
`docker-compose.yml` na raiz com três serviços:
| Serviço | Conteúdo | Porta |
|---|---|---|
| `db` | PostgreSQL 19, com volume nomeado | 5432 |
| `backend` | imagem construída de `backend/Dockerfile` (build Maven em múltiplos estágios) | 8080 |
| `frontend` | imagem construída de `frontend/Dockerfile` (build Vite + nginx, que também encaminha `/api` ao back-end) | 80 (exposta como 5173 ou 8081) |

- O avaliador roda só `docker compose up --build`.
- Para desenvolver: `docker compose up db` e as aplicações rodam localmente (`./mvnw spring-boot:run` e `npm run dev`).
- Credenciais do banco só para desenvolvimento, em variáveis de ambiente com valores padrão no Compose; nenhum segredo real no repositório.

## Alternativas consideradas
- Só o banco em contêiner: o avaliador teria que instalar Java 27 e Node 26.
- Sem Docker: o avaliador teria que instalar também o PostgreSQL.

## Consequências
**Positivas**
- Um comando para ver tudo funcionando.
- Ambiente igual em qualquer máquina.

**Negativas / cuidados**
- Exige Docker na máquina do avaliador (o README também explica como rodar sem ele).
