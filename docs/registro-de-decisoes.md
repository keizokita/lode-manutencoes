# Registro de Decisões — Teste Técnico "Lode Manutenções"

Metodologia: SDD (Spec-Driven Development). Fluxo: **Spec (o quê / por quê) → Plano e arquitetura (como) → Tarefas → Código**.
Cada passo fica registrado aqui, com data, opções consideradas, escolha e motivo. Isso serve de roteiro para a apresentação.

Status possíveis de uma decisão: `Proposta` → `Em debate` → `Aprovada` (ou `Rejeitada` / `Substituída por D-xxx`).

---

## Passo 1 — Formato e padrões das specs (16/12/2026)

**Status do passo:** Em debate

### Leitura do teste (insumo)
- Atividade 1: entidade Equipamento (id, nome, tipo, dataInstalacao, status) + endpoints de CRUD — Spring Boot + PostgreSQL.
- Atividade 2: interface em Vue 3 que lista em cards ou tabela, com uma cor por status e um filtro por nome em tempo real.
- Atividade 3: pelo menos 2 testes JUnit, um para "não cadastra sem nome" e outro para "alteração de status funciona".
- Atividade 4: Git com commits frequentes e descritivos (Backend, Frontend, Documentação) e repositório público.

### Ambiguidades identificadas (viram "Perguntas em aberto" nas specs)
| # | Ambiguidade | Onde será decidida |
|---|---|---|
| A1 | O contexto fala em "ordens de serviço", mas as atividades só pedem Equipamento | SPEC-00 (escopo) |
| A2 | "tipo" e "status" vêm com "Ex:". Lista fechada (enum) ou texto livre? | SPEC-01 |
| A3 | Qual é a "lógica de alteração de status"? Transição livre ou com regras? | SPEC-01 |
| A4 | dataInstalacao pode ser futura? É obrigatória? | SPEC-01 |
| A5 | O filtro em tempo real roda no navegador ou no servidor? | SPEC-03 / arquitetura |
| A6 | Em que camada fica a validação de "nome obrigatório"? | Arquitetura (passo 2) |

### Propostas em debate
| ID | Proposta | Recomendação |
|---|---|---|
| D-001 | Divisão das specs | Uma spec por atividade do teste, com o domínio em spec própria (00 Constituição, 01 Domínio, 02 API, 03 Interface, 04 Qualidade, 05 Versionamento e entrega) |
| D-002 | Template comum a todas as specs | Cabeçalho + Contexto + Escopo + Requisitos com ID + Regras + Critérios de aceite (Dado/Quando/Então) + Casos de borda + Perguntas em aberto + Histórico |
| D-003 | Specs sem decisão técnica | O "como" fica para o plano e as ADRs. A tecnologia obrigatória do teste fica só na Constituição |
| D-004 | Rastreabilidade por IDs | RN-xx, RF-xx, CA-xx. Os testes e os commits citam os IDs |
| D-005 | Idioma | Domínio em português (como no teste). Commits em português com prefixos do Conventional Commits |
| D-006 | Onde guardar | `docs/` no próprio repositório (specs, ADRs e este registro), versionado junto com o código |
| D-007 | Ordens de serviço | Fora do escopo; citar como evolução futura |

### Rodada de debate 1 (16/12/2026)
| ID | Decisão | Status | Motivo / observação |
|---|---|---|---|
| D-001 | Divisão híbrida: 00 Constituição, 01 Domínio, 02 API, 03 Interface, 04 Qualidade, 05 Versionamento e entrega | **Aprovada** | Mapeia direto para as atividades do teste. O domínio fica separado porque API, interface e testes dependem das mesmas regras |
| D-008 | Tipo e status são listas fechadas, com exatamente os valores do PDF (ignorando o "Ex:"). Tipo: Bomba, Painel, Tubulação. Status: Operacional, Manutenção Necessária, Crítico | **Aprovada** | Resolve A2. Sem valor "Outro" |
| D-009 | A alteração de status é livre: qualquer status pode ir para qualquer outro. Valida apenas que o novo valor existe na lista e é diferente do atual | **Aprovada** | Resolve A3. Dá base ao teste exigido: troca válida funciona; troca para o mesmo status ou para valor inexistente é recusada |
| D-010 | Contrato da API: tabela em markdown na SPEC-02. A forma de documentar o contrato (OpenAPI escrito antes ou gerado do código) é decidida junto com a construção da API, no passo de arquitetura | **Aprovada** | Interpretação de "vamos construir a API" (aguarda confirmação) |
| D-007 | Ordens de serviço fora do escopo: não criar a entidade `OrdemServico`; citar no README como evolução futura | **Aprovada** (16/12/2026) | Nenhuma atividade pede a OS. A "necessidade de manutenção" já é coberta pelo status "Manutenção Necessária". Resolve A1 |
| D-002 a D-006 | Template comum, specs sem tecnologia (exceto Constituição), IDs de rastreio em testes e commits, domínio e commits em português com Conventional Commits, tudo em `docs/` no repositório | **Aprovadas** (16/12/2026) | Aprovadas como propostas |

**Passo 1 concluído:** todas as decisões de formato aprovadas.

---

## Passo 1.1 — Primeiro rascunho das specs (16/12/2026)

**Status do passo:** Em debate

Arquivos em `docs/specs/`, todos na versão 0.1 com status "Em debate":
- `00-constituicao.md`
- `01-dominio-equipamento.md`
- `02-api.md`
- `03-interface.md`
- `04-qualidade.md`
- `05-versionamento-entrega.md`

Cada spec traz uma seção "Perguntas em aberto" com propostas. Elas serão resolvidas na rodada de debate 2 e registradas aqui com IDs D-011 em diante.

### Rodada de debate 2 (16/12/2026)
Regra combinada: perguntas não comentadas pelo usuário ficam aprovadas como propostas.

| ID | Pergunta | Decisão | Status |
|---|---|---|---|
| D-011 | PA-01 | Data de instalação obrigatória e não pode ser futura | **Aprovada** |
| D-012 | PA-02 | Nome com no máximo 100 caracteres, sem espaços nas pontas | **Aprovada** |
| D-013 | PA-03 | Status informado no cadastro; padrão "Operacional" | **Aprovada** |
| D-014 | PA-04 | Status só muda pela operação própria; a edição não mexe nele | **Aprovada** |
| D-015 | PA-08 | "Status igual ao atual" responde 422 | **Aprovada** |
| D-016 | PA-09 | Caminhos em `/api/equipamentos` | **Aprovada** |
| D-017 | PA-10 | Listagem em cards | **Aprovada** |
| D-018 | PA-11 | Filtro ignora maiúsculas e acentos | **Aprovada** |
| D-019 | PA-12 | Formulário em janela sobre a lista | **Aprovada** |
| D-020 | PA-13 | Testes extras T-03 a T-06; T-07 se der tempo | **Aprovada** |
| D-021 | PA-14 | Sem testes no front-end | **Aprovada** |
| D-022 | PA-15 | Uma branch por funcionalidade, com pull request | **Aprovada** |
| D-023 | PA-16 | Entrega marcada com a tag `v1.0.0` | **Aprovada** |
| D-024 | PA-17 | Repositório no GitHub | **Aprovada** |
| D-025 | PA-05 | **Mudou:** exclusão lógica. O equipamento recebe um campo separado `ativo` (sim/não); "excluir" marca como Desativado. Os três status do PDF continuam intactos. Desativados não aparecem na listagem e não podem ser consultados, editados nem ter o status alterado. Reativação fica fora do escopo | **Aprovada** |
| D-026 | PA-06 | **Mudou:** nomes únicos entre os equipamentos **ativos**. A comparação ignora maiúsculas, acentos e espaços nas pontas. Nome repetido responde 409 | **Aprovada** |

Motivos registrados:
- D-025: um 4º status misturaria "como o equipamento está" com "se ele ainda está em uso". A transição livre (D-009) permitiria ir de "Desativado" para "Crítico", e perderíamos o último status antes da desativação.
- D-026: nomes iguais não corrompem o banco (cada equipamento tem id), mas deixam o técnico sem saber qual "Bomba submersa" está crítica. A unicidade só entre ativos permite trocar uma bomba quebrada por uma nova com o mesmo nome.
- D-025 e D-026 foram aprovadas pela regra de "não comentado = aprovado", depois que o usuário pediu para fechar as specs. Depois, o usuário confirmou as duas explicitamente (rodada 3).

**Passo 1.1 concluído.**

---

## Passo 1.2 — Specs finalizadas para desenvolvimento (16/12/2026)

**Status do passo:** Concluído

- As seis specs foram para a versão 1.0, com status **Aprovada**, e todas as decisões D-001 a D-026 foram incorporadas.
- Criado `docs/specs/README.md` com a ordem de leitura, a ordem de implementação e as regras para o agente de desenvolvimento.
- Criado `CLAUDE.md` na raiz para o agente ler automaticamente na próxima sessão.
- Testes T-07 (nome repetido) e T-08 (desativação) entraram na SPEC-04 para cobrir as novas regras D-025 e D-026.

### Rodada de debate 3 (16/12/2026) — revisão das specs 1.0 → 1.1
| ID | Decisão | Status | Motivo |
|---|---|---|---|
| D-025 | Campo separado `ativo` | **Confirmada pelo usuário** | — |
| D-027 | Filtro para ver só os equipamentos desativados + operação de **reativar**. **Revisa D-025**, que deixava a reativação fora do escopo | **Aprovada** | Pedido do usuário: poder encontrar e reativar um equipamento desativado. O filtro sem reativação seria só um arquivo morto |
| D-028 | Equipamento desativado agora é visível: a consulta por id o devolve, e as respostas da API passam a trazer o campo `ativo`. Editar, alterar status ou desativar de novo um desativado responde **422** (antes era 404). 404 fica só para id inexistente | **Aprovada** (decorrência de D-027; confirmada pelo usuário) | Se o desativado aparece na tela, responder "não encontrado" ao tentar alterá-lo seria incoerente |
| D-029 | Reativação recusada com 409 se já houver outro equipamento ativo com o mesmo nome (RN-10); com 422 se o equipamento já estiver ativo. O status volta como estava antes da desativação | **Aprovada** | Mantém a unicidade de nomes entre ativos |
| D-030 | Argumento oficial para a apresentação sobre nomes únicos: nomes iguais não corrompem o banco (cada equipamento tem id), mas deixam o técnico sem saber qual "Bomba submersa" está crítica. A regra protege quem usa o sistema | **Aprovada** | Argumento mais forte do que "bagunçar o banco" |

Efeitos nas specs (versão 1.1):
- SPEC-00: reativação sai de "fora do escopo" e entra no escopo.
- SPEC-01: RN-09 revista, nova RN-11 (reativação), novos critérios CA-01.15 a CA-01.18.
- SPEC-02: RF-01 ganha o parâmetro `ativo`, nova RF-17 (reativar), novos critérios CA-02.9 a CA-02.13.
- SPEC-03: novas RF-18 (filtro de situação) e RF-19 (card desativado), novos critérios CA-03.12 a CA-03.15.
- SPEC-04: T-08 revisto, novo T-09 (reativação). O teste de API opcional passou a ser T-10.

### Pendências para o Passo 2 (arquitetura)
Itens que as specs deixam para a arquitetura de propósito (D-003):
| ID | Pendência | Origem |
|---|---|---|
| AQ-01 | Os filtros (nome e ativos/desativados) rodam no servidor ou no navegador | A5 / PA-07 / D-027 |
| AQ-02 | Em que camada fica a validação das regras (nome obrigatório etc.) | A6 |
| AQ-03 | Como documentar o contrato da API (OpenAPI antes ou gerado do código) | D-010 |
| AQ-04 | Versões de Java, Spring Boot, Node e bibliotecas | SPEC-00 |
| AQ-05 | Como garantir a unicidade do nome entre ativos (banco, serviço ou ambos) | D-026 |
| AQ-06 | Como criar e evoluir as tabelas do banco | SPEC-01 |
| AQ-07 | Como rodar o projeto localmente (ex.: contêineres) | SPEC-05 |
| AQ-08 | Organização das pastas do repositório (back-end e front-end) | SPEC-05 |

### Próximo passo
Passo 2 — Arquitetura do mini projeto (registrada em ADRs no formato MADR).

---

## Passo 2 — Arquitetura (16/12/2026)

**Status do passo:** Concluído (aprovado em 17/12/2026)
D-028 confirmada pelo usuário antes do início deste passo.

Versões conferidas na web em 16/12/2026:
- Spring Boot: a linha 4.2 é a atual (nov/2026); a 4.1 tem suporte até jul/2027.
- Node.js: o 26 virou LTS em out/2026.
- Vue: 3.6 ainda em RC em nov/2026; a linha estável é a 3.5.
- Vite: 8.

| ID | Pendência | Proposta (recomendação) | Alternativas consideradas | Status |
|---|---|---|---|---|
| D-031 | AQ-08 Organização do repositório | Monorepo: `backend/`, `frontend/`, `docs/` e `docker-compose.yml` na raiz | Dois repositórios (o teste pede um só) | **Aprovada** |
| D-032 | AQ-04 Versões | Java 25 (LTS), Spring Boot 4.2.x, Maven, PostgreSQL 18, Node 26 (LTS), Vue 3 estável mais recente, Vite 8, TypeScript | Java 21; Spring Boot 4.1; Gradle; JavaScript puro | **Aprovada** |
| D-033 | Estrutura do back-end | Camadas clássicas dentro do pacote da funcionalidade: controller → service → repository, com domínio e DTOs | Arquitetura hexagonal (exagero para uma entidade, P-02) | **Aprovada** |
| D-034 | AQ-02 Onde validar | Duas camadas: Bean Validation nos DTOs (gera o 400 com a lista de campos) + regras dentro da entidade (nome obrigatório, alteração de status, desativar/reativar). Unicidade no service | Só Bean Validation (regra presa à web); só na entidade (perde a lista de campos do 400) | **Aprovada** |
| D-035 | AQ-05 Unicidade do nome | Coluna `nome_normalizado` (minúsculas, sem acentos, sem espaços nas pontas) calculada no Java + índice único parcial no PostgreSQL só para ativos + checagem no service para a mensagem 409 | Só no service (falha com duas requisições simultâneas); extensão `unaccent` do PostgreSQL (exige função imutável extra) | **Aprovada** |
| D-036 | AQ-06 Tabelas do banco | Flyway com scripts SQL versionados; Hibernate só valida o esquema | Liquibase; Hibernate criando as tabelas sozinho (má prática) | **Aprovada** |
| D-037 | AQ-03 Documentação da API | springdoc-openapi gerando a documentação a partir do código, com Swagger UI | Escrever o OpenAPI antes e gerar código | **Aprovada** |
| D-038 | Tratamento de erros | Um tratador global que converte exceções próprias (404, 409, 422) e erros de validação (400) no formato da SPEC-02 | Formato padrão ProblemDetail do Spring (diverge da SPEC-02) | **Aprovada** |
| D-039 | DTOs e mapeamento | DTOs como `record`, conversão manual, sem Lombok e sem MapStruct | Lombok; MapStruct (ferramentas a mais para uma entidade) | **Aprovada** |
| D-040 | AQ-01 Filtros | Situação (`ativo`) no servidor. Nome filtrado no navegador, com a mesma normalização, a cada tecla. A API mantém `?nome=` conforme o contrato | Nome no servidor a cada tecla, com atraso curto (mais requisições, sem ganho para poucos registros) | **Aprovada** |
| D-041 | Front-end | Sem biblioteca de componentes: CSS próprio, com todas as cores, fontes e espaçamentos em variáveis num único arquivo de tokens, para receber a identidade visual da LODE (D-044). Sem Pinia (um composable `useEquipamentos` basta), axios, proxy do Vite para `/api` (evita configurar CORS) | Vuetify/PrimeVue; Pinia; fetch nativo; liberar CORS no back-end | **Aprovada** |
| D-042 | AQ-07 Como rodar | Docker Compose com banco, back-end e front-end: o avaliador sobe tudo com um comando. Para desenvolver, só o banco no Compose | Só o banco em contêiner; sem Docker | **Aprovada** |
| D-043 | Ferramentas de teste | JUnit + AssertJ; Mockito nos testes do service. T-10 (opcional) com Testcontainers e PostgreSQL real | Banco H2 em memória (comporta-se diferente do PostgreSQL) | **Aprovada** |

Rodada de debate 4 (17/12/2026): o usuário comentou só a D-041; as demais foram aprovadas pela regra de "não comentado = aprovado".

| ID | Decisão | Status | Motivo |
|---|---|---|---|
| D-044 | A interface terá uma identidade visual detalhada, baseada totalmente na identidade da empresa LODE, usando como referência o site oficial (https://www.lode.com.br/home). Ela será definida numa nova spec, a SPEC-06, num passo próprio, antes da parte visual do front-end. As cores de status da SPEC-03 (verde, âmbar, vermelho) continuam valendo | **Aprovada** (SPEC-06 pendente) | Pedido do usuário. Mostra cuidado com o contexto da empresa avaliadora |

Cada decisão virou uma ADR em `docs/adr/` (formato MADR): D-031 a D-043 → ADR-0001 a ADR-0013.

**Passo 2 concluído.**

---

### Rodada de debate 5 (17/12/2026)
| ID | Decisão | Status | Motivo |
|---|---|---|---|
| D-045 | Usar sempre a **última versão estável (GA)** de cada item, nunca beta/RC. Conferido em 17/12/2026: Java 27, Spring Boot 4.2.x, PostgreSQL 19, Node 26, Vue 3.5.x (3.6 ainda em RC), Vite 8.x. **Revisa D-032** (que previa Java 25 e PostgreSQL 18) | **Aprovada** | Pedido do usuário. Cuidado registrado na ADR-0002: Java 27 não é LTS |
| D-046 | A estrutura de pastas e camadas fica documentada em `docs/arquitetura.md`, além da ADR-0003 | **Aprovada** | Pedido do usuário: deixar a decisão de estrutura registrada nas docs |
| D-047 | O README terá um tutorial do avaliador ("Como testar em 5 minutos"), usando o Swagger UI e comandos `curl` (SPEC-05, RF-20) | **Aprovada** | Pedido do usuário |
| D-048 | Filtros no servidor: nome com pausa de digitação de 300 ms, cancelamento da busca anterior e filtros sincronizados com o endereço da página. **Substitui D-040.** Nova RF-21 e CA-03.16 na SPEC-03 (v1.2) | **Aprovada** | Na versão D-040, a regra de comparação de nomes ficaria duplicada em Java e TypeScript e poderia divergir, contrariando o P-04. A nova forma é a prática comum para listas com busca e serve para qualquer volume |

| D-049 | Imagem da arquitetura em `docs/imagens/arquitetura.png` (e o `.svg` de origem), exibida no topo do `README.md` inicial do repositório | **Aprovada** | Pedido do usuário. Imagem gerada com o mesmo conteúdo do Whiteboard |

Whiteboard da arquitetura criado: https://claude.ai/artifact/XTsCHQgKxv2bQ1AeUJu6zw (atualizado com a D-048)

---

## Passo 3 — Identidade visual (SPEC-06)

**Status do passo:** Concluído
Referência: site oficial da LODE (https://www.lode.com.br/home), analisado em 17/12/2026 no navegador, com estilos lidos direto da página.

Achados:
- A LODE é uma empresa de desenvolvimento de software de Maringá-PR. Slogan "We Love Code" e título "Apaixonados por tecnologia".
- Cores: roxo `#820AD1` (principal), ciano `#02E3E5` (secundária), verde-limão aprox. `#D8E018` (acento do logotipo).
- Fontes: Montserrat (títulos, 700) e Open Sans (texto, ~15 px).
- Botões com raio de 8 px e contorno ciano de 2 px sobre o roxo; selo em pílula ciano com maiúsculas espaçadas; ícones Font Awesome 5.

Rascunho: `docs/specs/06-identidade-visual.md` (v0.1). Perguntas em aberto PA-18 a PA-23, que viram decisões D-050 em diante.

### Rodada de debate 6 (17/12/2026)
O usuário pediu para melhorar a análise usando como referência o Instagram da LODE (@lode.welovecode). Achados: o logotipo é uma referência ao sinal de "loading" (arcos e círculos incompletos); os posts usam linhas paralelas finas, letras gigantes vazadas, palavras enormes em minúsculas ("hello"), limão como destaque e ciano como fundo.

| ID | Decisão | Status | Motivo |
|---|---|---|---|
| D-050 | PA-19: não copiar o slogan; reaproveitar só o estilo do selo | **Aprovada** (não comentada) | — |
| D-051 | PA-20: fontes Montserrat e Open Sans por pacotes npm (`@fontsource`), funcionando sem internet | **Aprovada** pelo usuário | — |
| D-052 | PA-21: cabeçalho roxo + área de trabalho clara | **Aprovada** (não comentada) | — |
| D-053 | PA-22: cores de status ajustadas da tabela de tokens | **Aprovada** (não comentada) | — |
| D-054 | PA-23: ícones Font Awesome Free via npm | **Aprovada** (não comentada) | — |
| D-055 | SPEC-06 v0.2: carregamento em arco ciano (conceito "loading"), linhas paralelas decorativas no cabeçalho, estados vazios no estilo "hello" e título em minúsculas (RF-28 a RF-31) | **Aprovada** pelo usuário | Proposta a partir do Instagram, a pedido do usuário |
| D-056 | PA-18: usar o **logotipo oficial da LODE** no cabeçalho, a partir dos arquivos do site, sem alterações (SPEC-06, RF-32). Os arquivos não vão no pacote: o navegador não permitiu exportá-los; o agente os baixa das URLs oficiais | **Aprovada** pelo usuário | O teste é para a própria LODE; o usuário aceitou que a tela pareça da empresa |

SPEC-06 v1.0 **aprovada**.

**Passo 3 concluído.**

---

## Implementação — decisões do desenvolvimento (17/12/2026)

| ID | Decisão | Status | Motivo |
|---|---|---|---|
| D-057 | O serviço `backend` do Docker Compose usa o fuso `America/Sao_Paulo` | **Aprovada** pelo usuário | O contêiner usava UTC. Das 21h à meia-noite no Brasil, "hoje" já era o dia seguinte, e a API aceitava uma data de instalação futura (RN-04) |
| D-058 | Mensagens de erro da API que a SPEC-01 não definia: "O nome deve ter no máximo 100 caracteres"; "O tipo é obrigatório"; "Tipo inválido. Valores aceitos: …"; "A data de instalação é obrigatória"; "A data de instalação não pode estar no futuro"; "Data de instalação inválida. Use o formato AAAA-MM-DD"; "O status é obrigatório"; "Status inválido. Valores aceitos: …"; "O equipamento já está com este status"; "Equipamento não encontrado"; "Corpo da requisição inválido"; "Parâmetro inválido: …"; "Erro interno" / "Ocorreu um erro inesperado" | **Aprovada** pelo usuário | A SPEC-02 exige uma mensagem em todo erro |
| D-059 | O campo `ativo` enviado no cadastro ou na edição é ignorado | **Aprovada** pelo usuário | Mesmo comportamento do `status` na edição (RF-04) |
| D-060 | Rota inexistente, método não permitido e tipo de conteúdo errado mantêm o código HTTP próprio (404, 405, 415). **Ajusta a ADR-0008**, que previa 500 para "qualquer outro erro" | **Aprovada** pelo usuário | São erros de quem chama, não falhas do servidor |
| D-061 | Mensagens de sucesso da tela: "Equipamento cadastrado", "Equipamento atualizado", "Status alterado", "Equipamento desativado", "Equipamento reativado". Falha de conexão numa ação: "Não foi possível concluir a operação. Tente novamente" | **Aprovada** pelo usuário | A RNF-02 exige uma mensagem por ação |
| D-062 | Os três estados vazios usam a palavra "opa!" (RF-30) | **Aprovada** pelo usuário | A SPEC-06 trazia "opa" só como exemplo |
| D-063 | A pílula "EQUIPAMENTOS" sai da tela, e o título passa a ser "Equipamentos", com inicial maiúscula. Altera RF-27 e RF-31 (SPEC-06 v1.1) | **Aprovada** pelo usuário | A pílula repetia o título logo abaixo |
| D-064 | Textos da tela que as specs não definiam: "Instalado em", "Buscar por nome", "Alterar status", "Cadastrar equipamento", "Editar equipamento", "Selecione", "Salvar" e "Cancelar" | **Aprovada** pelo usuário | Rótulos necessários para os requisitos da SPEC-03 |
| D-065 | Cinco tipos novos: Reservatório, Válvula, Filtro, Hidrômetro e Sensor de Nível. **Amplia a D-008**, que usava só os três exemplos do PDF. A lista continua fechada | **Aprovada** (pedido do usuário; lista escolhida no desenvolvimento) | São os equipamentos que acompanham a bomba num poço artesiano: armazenar, controlar, tratar e medir a água |
| D-066 | Filtro por status na API (`status` em RF-01) e na tela (RF-33), também no endereço da página | **Aprovada** (pedido do usuário) | Responde direto à pergunta do sistema: quais equipamentos precisam de manutenção |
| D-067 | Ícone da aba com uma gota (RF-35) | **Aprovada** (pedido do usuário; desenho escolhido no desenvolvimento) | O logotipo oficial não é quadrado e fica ilegível em 16 px, e a RF-32 proíbe recortá-lo |
| D-068 | Movimento padronizado por tokens (RF-34), cards com contorno e mais espaço, listas de opções estilizadas e "MANUTENÇÕES" em maiúsculas. As listas usam o `<select>` nativo com `appearance: base-select` | **Aprovada** (pedido do usuário) | O `<select>` nativo mantém teclado e leitor de tela sem biblioteca; navegadores sem suporte mostram a lista padrão |
| D-069 | Os cards surgem de novo a cada resultado de busca ou filtro, e a opção sob o mouse nas listas ganha realce lilás (token `--cor-realce`) | **Aprovada** (pedido do usuário) | O realce anterior quase não se distinguia do branco. O surgimento vale para todos os filtros, para o movimento ser o mesmo |
| D-070 | Calendário próprio no campo de data (RF-36), com os rótulos "Abrir calendário", "Mês anterior", "Próximo mês", "Ano anterior" e "Próximo ano" | **Aprovada** (pedido do usuário; desenho escolhido no desenvolvimento) | O calendário do navegador não aceita estilo. O campo continua sendo `<input type="date">`, então a digitação e o leitor de tela funcionam como antes, sem biblioteca |

---

## Passo 4 — Extras para quem vai avaliar (17/12/2026)

> Renumeração aprovada pelo usuário em 17/12/2026: este passo foi planejado com os IDs D-057 a D-065 e RF-34 a RF-41, que o desenvolvimento já tinha usado. Aqui eles são D-071 a D-079 e RF-37 a RF-44.

**Status do passo:** Planejamento concluído

Tópicos trazidos pelo usuário: formato dos commits (skill smart-commit, criada por ele); modelagem do banco com imagem no README; histórico das principais decisões; principais prompts e o raciocínio por trás deles; explicação das specs e dos nomes; como acessar o banco; onde estão as principais classes do back-end; motivação da organização de pastas do back e do front.

| ID | Proposta | Status |
|---|---|---|
| D-071 | README como vitrine, com uma seção "Para quem vai avaliar" que aponta para guias curtos em `docs/` | Em debate |
| D-072 | Juntar "principais classes" e "organização de pastas" num único `docs/guia-do-codigo.md` | Em debate |
| D-073 | Juntar "modelagem" e "acesso ao banco" num único `docs/banco-de-dados.md`, com diagrama em Mermaid | Em debate |
| D-074 | Adminer no Docker Compose, num perfil opcional, para abrir o banco pelo navegador (vira ADR-0014) | Em debate |
| D-075 | Formato do pedido: SPEC-07 (o quê, com critérios de aceite) + prompt curto apontando para ela | Em debate |
| D-076 | Divisão: documentos que não dependem do código são escritos agora, nesta conversa; os que dependem do código ficam com o agente, numa Fase 7 antes da tag `v1.0.0` | Em debate |

### Rodada de debate 7 (17/12/2026)
| ID | Decisão | Status |
|---|---|---|
| D-071 | README como vitrine + seção "Para quem vai avaliar" com links para guias em `docs/` | **Aprovada** (não comentada) |
| D-072 | `docs/guia-do-codigo.md` junta organização de pastas (motivação) e mapa das classes | **Aprovada** (não comentada) |
| D-073 | `docs/banco-de-dados.md` junta modelagem e acesso. **Mudou:** a modelagem vai como **imagem PNG** (`docs/imagens/modelo-banco.png`), a pedido do usuário; o Mermaid fica só como versão em texto dentro do guia | **Aprovada** |
| D-074 | Adminer no Docker Compose (perfil opcional) | **Rejeitada** (o usuário seguiu sem objeção a recomendação). O usuário pediu opinião, lembrando que exigiria tutorial e justificativa. Recomendação do Claude: **não incluir**. Quem avalia já sabe usar `psql` e DBeaver, o guia do banco já traz comandos prontos, e o Adminer seria um serviço, uma credencial exposta e um tutorial a mais para algo que não faz parte do teste (P-02) |
| D-075 | SPEC-07 + prompt curto para o agente | **Aprovada** (não comentada) |
| D-076 | Claude escreve agora o que não depende do código; o agente faz a parte que depende do código (Fase 7); depois as duas partes são **mescladas** de forma organizada e concisa | **Aprovada**, com o passo de mesclagem pedido pelo usuário |
| D-077 | A skill smart-commit (criada pelo usuário) vai para o repositório em `.claude/skills/smart-commit/`, e o próprio agente de desenvolvimento a copia e explica | **Aprovada** |
| D-078 | `docs/prompts/` inclui o pedido inicial do usuário (onde o SDD começou), além dos prompts do agente | **Aprovada** |
| D-079 | Diagrama de classes UML do back-end em PNG, em `docs/guia-do-codigo.md`, gerado pelo agente a partir do código real (SPEC-07, RF-44). Complementa o modelo do banco, não o substitui: o banco mostra como os dados ficam guardados; o diagrama mostra que as regras vivem nos métodos da entidade | **Aprovada** |

**Passo 4 concluído** na parte de planejamento. Falta a execução (Fase 7, agente) e a mesclagem (Fase 8).

Parte do Claude entregue em 17/12/2026: `docs/decisoes-principais.md`; `docs/prompts/` (README com o raciocínio, 01 planejamento, 02 back-end, 03 front-end); seção "Para quem vai avaliar" em `docs/specs/README.md`; motivação das pastas em `docs/guia-do-codigo.md`; imagem `docs/imagens/modelo-banco.png` (desenhada a partir da ADR-0006); SPEC-07; Fases 7 e 8 no índice. A tag de entrega passou do fim da Fase 6 para o fim da Fase 8.
### Revisão da Fase 7 (17/12/2026)
| ID | Decisão | Status |
|---|---|---|
| D-080 | Ajustes nos documentos prontos, sugeridos pelo agente: a imagem do banco mostra os 8 tipos e a migração V2; as decisões principais citam as melhorias (D-063 a D-070); os textos dizem que os commits citam a spec, e não cada regra; link para o relato do agente; `CLAUDE.md` manda ler as 8 specs | **Aprovada** pelo usuário |
