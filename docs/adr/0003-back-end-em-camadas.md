# ADR-0003 — Back-end em camadas

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-033 · **Pendência resolvida:** —
**Specs relacionadas:** SPEC-01, SPEC-02

## Contexto
O sistema tem uma entidade e sete operações. A estrutura precisa ser fácil de ler por um avaliador e mostrar separação de responsabilidades sem exagero (P-02).

## Decisão
Camadas clássicas, num pacote por funcionalidade:
```
br.com.lode.manutencoes
└── equipamento/
    ├── controller/   recebe as requisições HTTP e devolve as respostas (SPEC-02)
    ├── service/      orquestra as operações e verifica a unicidade do nome
    ├── domain/       entidade Equipamento, enums Tipo e Status, regras (SPEC-01)
    ├── repository/   acesso ao banco (Spring Data JPA)
    ├── dto/          records de entrada e saída
    └── exception/    exceções próprias
└── shared/
    └── error/        tratador global de erros (ADR-0008)
```
O fluxo é sempre controller → service → repository. O controller não acessa o repository diretamente.

## Alternativas consideradas
- Arquitetura hexagonal (portas e adaptadores): boa para sistemas maiores, mas aqui criaria interfaces e camadas sem ganho real para uma entidade.

## Consequências
**Positivas**
- Estrutura que qualquer avaliador Java reconhece na hora.
- Cada camada tem uma responsabilidade clara.

**Negativas / cuidados**
- A entidade usa anotações JPA, então o domínio não é totalmente independente do banco. Aceitável para o tamanho do projeto.
