# ADR-0001 — Organização do repositório em monorepo

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-031 · **Pendência resolvida:** AQ-08
**Specs relacionadas:** SPEC-05

## Contexto
O teste pede um repositório remoto com o histórico de back-end, front-end e documentação. O projeto tem duas aplicações (Spring Boot e Vue) e a pasta de specs.

## Decisão
Um único repositório com esta estrutura na raiz:
```
/
├── backend/            projeto Spring Boot (Maven)
├── frontend/           projeto Vue 3 (Vite)
├── docs/
│   ├── specs/          SPEC-00 a SPEC-06
│   ├── adr/            estas ADRs
│   └── registro-de-decisoes.md
├── docker-compose.yml
├── CLAUDE.md
└── README.md
```

## Alternativas consideradas
- Dois repositórios (back-end e front-end): o teste pede um só, e o histórico ficaria dividido.

## Consequências
**Positivas**
- O avaliador vê toda a evolução num único histórico (CA-05.1).
- Specs e código ficam lado a lado.

**Negativas / cuidados**
- Os comandos de build de cada aplicação rodam dentro da sua pasta.
