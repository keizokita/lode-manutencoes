# Arquitetura — visão geral e estrutura do projeto

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-046
Resumo das ADRs de `docs/adr/`. Em caso de dúvida, a ADR é que vale.
Quadro visual (Whiteboard): https://claude.ai/artifact/XTsCHQgKxv2bQ1AeUJu6zw
Imagem para o README: `docs/imagens/arquitetura.png`

## Visão geral
Um repositório com três partes que sobem juntas no Docker Compose (ADR-0001, ADR-0012):

```
Navegador ──► Front-end (Vue 3.5 + Vite 8 + TS, servido por nginx)
                 │  HTTP /api (JSON)
                 ▼
              Back-end (Java 27 + Spring Boot 4.2)
                 │  JPA / SQL
                 ▼
              PostgreSQL 19 (tabelas criadas pelo Flyway)
```

Versões: sempre a última estável (ADR-0002, D-045).

## Caminho de uma requisição (ex.: alterar status, RF-05)
1. O card chama `useEquipamentos().alterarStatus(id, status)`.
2. O cliente axios envia `PATCH /api/equipamentos/{id}/status`. Em desenvolvimento o proxy do Vite, e no Docker o nginx, encaminham para o back-end (ADR-0011).
3. O controller valida o DTO com Bean Validation e chama o service (ADR-0003, ADR-0004).
4. O service busca a entidade no repository (404 se não existir) e chama `equipamento.alterarStatus(novo)`.
5. A entidade aplica as regras: recusa se estiver desativada (RN-09) ou se o status for igual ao atual (RN-07). As duas viram 422.
6. O service salva e devolve o DTO de resposta. Qualquer exceção é convertida pelo tratador global no formato da SPEC-02 (ADR-0008).
7. O composable atualiza a lista e o card muda de cor sem recarregar a página.

## Estrutura de pastas (D-046)
A estrutura abaixo é a decisão registrada. O agente de desenvolvimento segue estes nomes de pastas; nomes de classes são sugestões e podem variar, desde que fiquem na pasta certa.

### Raiz
```
/
├── backend/
├── frontend/
├── docs/
│   ├── specs/                  SPEC-00 a SPEC-07
│   ├── prompts/                prompts do projeto e o raciocínio por trás deles
│   ├── decisoes-principais.md  as 10 decisões que mais definem o projeto
│   ├── guia-do-codigo.md       organização e mapa das classes
│   ├── banco-de-dados.md       modelo e acesso ao banco (Fase 7)
│   ├── commits.md              padrão de commits e skill smart-commit (Fase 7)
│   ├── adr/                    ADR-0001 a ADR-0013
│   ├── arquitetura.md          este arquivo
│   └── registro-de-decisoes.md
├── docker-compose.yml
├── CLAUDE.md
└── README.md                   inclui o tutorial do avaliador (SPEC-05, RF-20)
```

### Back-end (ADR-0003)
```
backend/
├── Dockerfile
├── mvnw, mvnw.cmd, .mvn/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/br/com/lode/manutencoes/
    │   │   ├── ManutencoesApplication.java
    │   │   ├── equipamento/
    │   │   │   ├── controller/   EquipamentoController
    │   │   │   ├── service/      EquipamentoService
    │   │   │   ├── domain/       Equipamento, Tipo, Status, NomeNormalizador
    │   │   │   ├── repository/   EquipamentoRepository
    │   │   │   ├── dto/          EquipamentoCadastroRequest, EquipamentoEdicaoRequest,
    │   │   │   │                 AlteracaoStatusRequest, EquipamentoResponse
    │   │   │   └── exception/    EquipamentoNaoEncontradoException, NomeEmUsoException,
    │   │   │                     RegraNegocioException, DadoInvalidoException
    │   │   └── shared/error/     TratadorGlobalDeErros, ErroResponse
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/     V1__cria_tabela_equipamento.sql,
    │                             V2__amplia_tipos_de_equipamento.sql
    └── test/java/br/com/lode/manutencoes/equipamento/
        ├── domain/               testes da entidade (T-01, T-02, T-04, T-05, T-08, T-09)
        ├── service/              testes do service com Mockito (T-03, T-06, T-07)
        └── api/                  T-10 opcional (Testcontainers)
```
Regra de dependência: controller → service → repository. A entidade não conhece controller nem service.

### Front-end (ADR-0011)
```
frontend/
├── Dockerfile
├── nginx.conf                  serve a tela e encaminha /api para o back-end
├── vite.config.ts              proxy /api em desenvolvimento
├── package.json
├── public/favicon.svg          ícone da aba (SPEC-06, RF-35)
└── src/
    ├── main.ts
    ├── App.vue                 tela única
    ├── assets/tokens.css       cores, fontes, espaçamentos da SPEC-06
    ├── assets/base.css         estilos comuns: botões, campos, listas de opções
    ├── assets/marca/           logotipos oficiais da LODE (SPEC-06, RF-32)
    ├── components/             EquipamentoCard, EquipamentoForm, FiltroNome, FiltroStatus,
    │                           SeletorSituacao, CampoData, Janela, ConfirmacaoDialog, Mensagem,
    │                           Cabecalho, EstadoVazio, IndicadorCarregamento
    ├── composables/            useEquipamentos.ts
    ├── services/               api.ts (instância axios + interceptor de erros)
    ├── types/                  equipamento.ts (tipos espelhando a SPEC-02)
    ├── utils/                  formatarData.ts, surgir.ts, urlFiltros.ts (filtros ↔ endereço da página)
    └── constants/              rotulos.ts (textos e cores de tipo e status)
```

## Mapa de decisões
| Tema | ADR |
|---|---|
| Repositório | ADR-0001 |
| Versões | ADR-0002 |
| Camadas do back-end | ADR-0003 |
| Validação | ADR-0004 |
| Nome único | ADR-0005 |
| Banco e migrações | ADR-0006 |
| Documentação da API | ADR-0007 |
| Erros | ADR-0008 |
| DTOs | ADR-0009 |
| Filtros | ADR-0010 |
| Front-end | ADR-0011 |
| Docker Compose | ADR-0012 |
| Testes | ADR-0013 |
