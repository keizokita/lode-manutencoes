# 02 — Prompt do back-end (Fases 0 a 4)

**Para:** agente de desenvolvimento · **Escrito por:** Claude, na conversa de planejamento · **Data:** 17/12/2026
Texto enviado ao agente, sem edição. O raciocínio por trás da estrutura está em [`README.md`](README.md).

````markdown
# Tarefa: iniciar o desenvolvimento do teste técnico "Lode Manutenções" (back-end)

## Contexto
Este repositório é um teste técnico para Desenvolvedor Júnior (Java + Spring Boot, Vue 3, PostgreSQL).
O projeto segue SDD (Spec-Driven Development): spec → arquitetura → código. As specs e a arquitetura já foram decididas e aprovadas; **seu trabalho é implementar exatamente o que está escrito, sem inventar nada**.

Se o repositório ainda não tiver os arquivos `README.md`, `CLAUDE.md` e a pasta `docs/`, descompacte o anexo `lode-manutencoes-docs.zip` na raiz antes de qualquer outra coisa.

## Escopo desta sessão
Fases 0, 1, 2, 3 e 4 de `docs/specs/README.md`: leitura, estrutura do projeto, back-end completo e testes.
**Não faça nesta sessão:** front-end (Fase 5), identidade visual (SPEC-06, ainda não existe) e o README final (Fase 6). Ao terminar a Fase 4, pare e entregue o relatório descrito no fim deste prompt.

## Passo 1 — Leitura obrigatória (Fase 0), nesta ordem
1. `CLAUDE.md`
2. `docs/specs/README.md` (índice, ordem de execução, regras e armadilhas)
3. `docs/specs/00-constituicao.md` → `01` → `02` → `03` → `04` → `05`
4. `docs/arquitetura.md`
5. `docs/adr/README.md` e as ADRs 0001 a 0013, em ordem
6. `docs/registro-de-decisoes.md`

Depois de ler, escreva um resumo curto (até 15 linhas) do que vai construir. Liste qualquer contradição ou lacuna que encontrar. Se houver uma contradição que impeça seguir, pare e pergunte. Se não houver, continue sem esperar resposta.

## Passo 2 — Estrutura e primeiro commit (Fase 1)
1. Primeiro commit na `main`, com os arquivos do pacote como estão:
   `docs(docs): adiciona specs, ADRs e registro de decisões [SPEC-00]`
2. Confira de novo na web a **última versão estável (GA)** de cada item da ADR-0002. Nada de milestone, beta ou RC. A referência de 17/12/2026 é:
   - Java 27
   - Spring Boot 4.2.x
   - PostgreSQL 19
   - Maven via Maven Wrapper

   Se uma versão não funcionar (ex.: imagem Docker inexistente), use a estável imediatamente anterior e anote o desvio no relatório final.
3. Crie `backend/` exatamente com a estrutura de `docs/arquitetura.md`:
   - pacote `br.com.lode.manutencoes`, com `equipamento/{controller,service,domain,repository,dto,exception}` e `shared/error`;
   - dependências mínimas: Web, Validation, Data JPA, PostgreSQL Driver, Flyway (com o módulo do PostgreSQL), springdoc-openapi (versão compatível) e Testcontainers (só para o T-10 opcional). Sem Lombok e sem MapStruct (ADR-0009).
4. Crie `docker-compose.yml` na raiz com os serviços `db` (PostgreSQL 19, volume nomeado, credenciais de desenvolvimento por variáveis de ambiente com valores padrão) e `backend` (Dockerfile com build em múltiplos estágios). O serviço `frontend` fica para a Fase 5.
5. `application.yml`: `spring.jpa.hibernate.ddl-auto=validate`, conexão por variáveis de ambiente e porta 8080.

## Passo 3 — Domínio e testes obrigatórios (Fase 2)
Specs: SPEC-01 e SPEC-04. ADRs: 0004, 0005, 0006.
1. Migração `V1__cria_tabela_equipamento.sql`, com a tabela, os `CHECK`s e o índice único parcial da ADR-0005/0006.
2. Enums `Tipo` (BOMBA, PAINEL, TUBULACAO) e `Status` (OPERACIONAL, MANUTENCAO_NECESSARIA, CRITICO), cada um com o seu texto de exibição.
3. Entidade `Equipamento` com **somente** os campos da SPEC-01 mais `nome_normalizado`. As regras ficam dentro dela (ADR-0004):
   - construtor e edição validam RN-01, RN-02 e RN-04;
   - `alterarStatus(novo)` aplica RN-07 e RN-09;
   - `desativar()` aplica RN-09;
   - `reativar()` aplica RN-11 (a checagem de nome repetido fica no service).
4. `NomeNormalizador`: remove espaços nas pontas, passa para minúsculas e tira acentos (Normalizer NFD).
5. Testes **T-01** (não cadastra sem nome: nulo, vazio, só espaços) e **T-02** (troca válida altera; mesmo status é recusado; valor nulo/fora da lista é recusado). São JUnit + AssertJ puros, sem subir o Spring, e cada um tem um `@DisplayName` que cita o critério (ex.: "CA-01.1 — recusa cadastro sem nome").
6. `./mvnw test` precisa passar.

## Passo 4 — API (Fase 3)
Spec: SPEC-02. ADRs: 0003, 0007, 0008, 0009, 0010.
Uma operação por branch (`feat/<descricao-curta>`), nesta ordem: RF-03 Cadastrar → RF-01 Listar → RF-02 Buscar por id → RF-04 Editar → RF-05 Alterar status → RF-06 Desativar → RF-17 Reativar.
- Antes da primeira operação, faça numa branch própria o tratador global de erros e o formato de erro da SPEC-02 (400, 404, 409, 422).
- RF-01 aceita `ativo` (padrão `true`) e `nome`. O filtro por nome roda no servidor: compara com `nome_normalizado` por "contém", com `%` e `_` escapados, e termo vazio é ignorado (ADR-0010).
- As mensagens de erro são exatamente as da SPEC-01.
- A resposta traz o campo `ativo`, mas ele nunca é aceito na entrada. Em RF-04, o campo `status` enviado é ignorado.
- Cada controller tem uma descrição no Swagger citando o ID (ex.: "RF-03 — Cadastrar equipamento").
- Cada branch volta para a `main` por pull request, com título no padrão de commit e, na descrição, a lista de critérios atendidos (CA-02.x). Se não for possível abrir PR nesta sessão, faça o merge com `--no-ff` e avise no relatório.

## Passo 5 — Testes extras (Fase 4)
Nesta ordem: T-03, T-04, T-05, T-06, T-07, T-08, T-09 (SPEC-04, ADR-0013).
- Os testes de entidade são JUnit puro; os de service usam Mockito com o repository simulado.
- T-10 (API de ponta a ponta com Testcontainers) **só se houver tempo e Docker disponível**. Nunca troque o PostgreSQL por H2.

## Regras inegociáveis
1. **Não invente:** nada de campos, valores, endpoints, mensagens ou regras fora das specs.
2. **Na dúvida, pare e pergunte.** Não preencha lacunas com suposições. Se algo não estiver nas specs ou nas ADRs, pergunte.
3. **Não altere specs nem ADRs.** Se achar que algo deveria mudar, proponha no relatório. Decisões novas só entram no registro depois da minha aprovação (próximo ID: D-050).
4. **Commits pequenos e frequentes**, em português, no formato `tipo(escopo): descrição no imperativo [SPEC-xx]`. Escopos: `backend`, `docs`, `infra`.
5. **Siga a ordem das fases e das listas.** Não adiante a Fase 5.
6. **Sem segredos no repositório:** credenciais só de desenvolvimento, por variáveis de ambiente.

## Armadilhas (releia antes de cada operação)
- "Desativado" **não é status**: é o campo `ativo = false`. Existem exatamente 3 status.
- "Excluir" (RF-06) **não apaga** o registro.
- Desativado é visível (consulta por id e `ativo=false`), mas editar, alterar status ou desativar de novo responde **422**. **404** é só para id inexistente.
- Reativar devolve o status de antes. Responde **409** se outro equipamento ativo tiver o mesmo nome e **422** se o equipamento já estiver ativo.
- A edição (RF-04) **nunca** muda o status.
- O nome é único só entre **ativos**, ignorando maiúsculas, acentos e espaços nas pontas. Na edição, o equipamento não conflita consigo mesmo.
- Status igual ao atual → **422**; nome repetido → **409**; dado inválido → **400**.

## Como verificar antes de cada merge
- `./mvnw test` passa.
- A aplicação sobe com `docker compose up db` + `./mvnw spring-boot:run`, e o Flyway aplica a migração sem erro.
- No Swagger UI, a operação da branch responde como a SPEC-02 descreve, inclusive nos erros.

## Relatório ao terminar a Fase 4 (ou ao parar por dúvida)
1. O que foi feito, por fase.
2. A lista de commits e PRs (ou merges).
3. O resultado de `./mvnw test` (quantos testes, quais IDs T-xx).
4. As versões usadas de fato e qualquer desvio da ADR-0002.
5. Dúvidas, lacunas ou sugestões de mudança nas specs, sem aplicá-las.
6. O que fica para a próxima sessão (Fase 5 em diante).
````
