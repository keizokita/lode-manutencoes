# ADR-0002 — Versões e ferramentas de build

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-032 · **Pendência resolvida:** AQ-04
**Specs relacionadas:** SPEC-00

## Contexto
A SPEC-00 impõe Java com Spring Boot, Vue 3 e PostgreSQL, mas não define versões. Versões conferidas na web em 16/12/2026.

## Decisão
**Regra (D-045):** usar sempre a **última versão estável (GA)** de cada item no momento de criar o projeto. Nunca usar milestone, beta ou RC.

Versões estáveis conferidas na web em 17/12/2026:
| Item | Versão | Observação |
|---|---|---|
| Java | 27 | Lançado em 15/09/2026. Não é LTS: o suporte gratuito acaba com a chegada do Java 28 (mar/2027) |
| Spring Boot | 4.2.x | 4.2.0 lançado em 19/11/2026; compatível com Java 17 a 27 |
| Build do back-end | Maven, pelo Maven Wrapper (`mvnw`) que o start.spring.io gera | — |
| PostgreSQL | 19 | Lançado em 19/11/2026 |
| Node.js | 26 | LTS desde out/2026; é a versão mais recente |
| Vue | 3.5.x | A 3.6 ainda está em RC: não usar |
| Vite | 8.x | — |
| TypeScript e demais bibliotecas | a versão que o `npm create vue@latest` instalar | — |

Ao criar o projeto, o agente confere de novo se surgiu versão estável mais nova. Se uma ferramenta não funcionar com alguma versão (ex.: uma imagem Docker ainda não publicada), usa a estável imediatamente anterior e registra a troca no registro de decisões.

## Alternativas consideradas
- Java 25 (LTS): suporte mais longo, mas o usuário pediu a última versão estável de tudo (D-045).
- Spring Boot 4.1: suporte até jul/2027; a 4.2 é a linha atual.
- Gradle: igualmente bom; Maven é mais comum nas vagas Java no Brasil.
- JavaScript puro no front-end: TypeScript pega erros de tipo cedo e é familiar para quem vem do Angular.

## Consequências
**Positivas**
- Stack mais atual possível.
- Maven Wrapper dispensa instalar Maven na máquina do avaliador.

**Negativas / cuidados**
- Java 27 não é LTS. Para uma entrega de teste técnico isso não pesa, mas vale citar na apresentação.
- Ferramentas como Flyway podem avisar que o PostgreSQL 19 é mais novo do que a versão que testaram; o aviso não impede o uso.
- Java 27 e Node 26 precisam estar instalados para rodar fora do Docker (o Docker resolve isso, ADR-0012).
