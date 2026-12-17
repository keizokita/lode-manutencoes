<!-- A imagem de arquitetura fica sempre no topo deste README (D-049). Atualize-a em docs/imagens/ se a arquitetura mudar. -->
![Arquitetura — Lode Manutenções](docs/imagens/arquitetura.png)

# Lode Manutenções — gestão de equipamentos de poços artesianos

Teste técnico para Desenvolvedor Júnior (Java + Spring Boot, Vue 3, PostgreSQL).
Módulo para cadastrar equipamentos, acompanhar o status de cada um (Operacional, Manutenção Necessária, Crítico) e indicar quais precisam de manutenção.

> **Status:** em desenvolvimento. Este README é completado ao final (SPEC-05, Fase 6).

## Como o projeto foi feito
Desenvolvimento orientado a especificações (SDD): **spec → arquitetura → código**.
- Especificações: [`docs/specs/`](docs/specs/README.md)
- Decisões de arquitetura (ADRs): [`docs/adr/`](docs/adr/README.md)
- Visão geral e estrutura de pastas: [`docs/arquitetura.md`](docs/arquitetura.md)
- Registro de todas as decisões e motivos: [`docs/registro-de-decisoes.md`](docs/registro-de-decisoes.md)

## Stack
Java 27 · Spring Boot 4.2 · PostgreSQL 19 · Flyway · Vue 3.5 · Vite 8 · TypeScript · Docker Compose

## Como rodar
_A completar na Fase 6 (SPEC-05, RF-16)._

## Como testar em 5 minutos
_A completar na Fase 6 (SPEC-05, RF-20)._

## Evoluções futuras
_A completar na Fase 6 (ex.: ordens de serviço, busca indexada com `pg_trgm`)._
