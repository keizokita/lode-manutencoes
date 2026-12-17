# Specs do projeto — índice e ordem obrigatória

Projeto: módulo de equipamentos da "Lode Manutenções" (teste técnico, Java + Spring Boot, Vue 3, PostgreSQL).
Metodologia: SDD. **Spec (o quê) → Arquitetura (como) → Implementação.**
Todas as specs estão **Aprovadas** (SPEC-00 a SPEC-07). Decisões e motivos: `docs/registro-de-decisoes.md`.

---

## Para quem vai avaliar
**O que é SDD.** Spec-Driven Development: antes do código, escreve-se *o que* o sistema faz (specs) e só depois *como* (ADRs). O código implementa as specs, e quem implementou aqui foi um agente de IA. As seções 2 e 3 deste arquivo são instruções para esse agente.

**Por que esses nomes.**
- Cada arquivo segue o padrão `NN-tema.md`. O número é a **ordem de dependência**: a 01 depende da 00, a 02 depende da 01, e assim por diante. Em caso de conflito, vale a de número menor.
- **00 — Constituição** vem do GitHub Spec Kit: são os princípios e limites fixos que valem para todas as outras specs. É a única que cita tecnologia.
- As demais seguem as atividades do teste: 01 domínio (o Equipamento e suas regras), 02 API, 03 interface, 04 qualidade (testes), 05 versionamento e entrega. Depois vieram 06 identidade visual e 07 documentação para quem vai avaliar.
- Toda spec tem o mesmo esqueleto: cabeçalho (status, versão, origem no teste), contexto, requisitos, regras, critérios de aceite, casos de borda e histórico.

**Glossário dos IDs.** Os IDs são únicos no projeto inteiro e aparecem nas specs e nos testes. Os commits citam a spec (ex.: `[SPEC-01]`).
| Prefixo | Significa | Exemplo |
|---|---|---|
| P | Princípio da Constituição | P-04 — o servidor é a fonte da verdade |
| RN | Regra de negócio | RN-07 — alteração de status |
| RF / RNF | Requisito funcional / não funcional | RF-05 — alterar status |
| CA | Critério de aceite (Dado / Quando / Então) | CA-01.6 — recusa o mesmo status |
| T | Teste | T-02 — testa RN-07 |
| PA | Pergunta em aberto, já resolvida | PA-04 |
| D | Decisão no registro | D-048 — filtros no servidor |
| AQ | Pendência de arquitetura, resolvida por uma ADR | AQ-01 → ADR-0010 |

Exemplo de rastreio: a regra RN-07 tem os critérios CA-01.5 a CA-01.7, que são cobertos pelo teste T-02. Os commits dessa parte citam `[SPEC-01]` ou `[SPEC-04]`.

---

## 1. Ordem de leitura

Leia **todas**, nesta ordem, antes de escrever qualquer código. Cada spec depende das anteriores.

| Ordem | Arquivo | Conteúdo | Depende de |
|---|---|---|---|
| 1 | `00-constituicao.md` | Princípios, stack, escopo, Definition of Done | — |
| 2 | `01-dominio-equipamento.md` | Campos, valores permitidos, regras RN-01 a RN-11 | 00 |
| 3 | `02-api.md` | Operações RF-01 a RF-06 e RF-17, formato de erro, códigos HTTP | 00, 01 |
| 4 | `03-interface.md` | Tela, cores, filtros, estados, RF-07 a RF-12, RF-18, RF-19 e RF-21 | 00, 01, 02 |
| 5 | `04-qualidade.md` | Testes T-01 a T-10 e a quais critérios atendem | 01, 02 |
| 6 | `05-versionamento-entrega.md` | Padrão de commits, branches, entrega | 00 |
| 7 | `06-identidade-visual.md` | Identidade visual baseada na LODE: tokens, fontes, logotipo, componentes | 03 |
| 8 | `07-documentacao-avaliador.md` | Guias para quem vai avaliar: commits, banco, decisões, prompts, specs, código | todas |

Se duas specs parecerem se contradizer, vale a de número **menor** (a 01 manda na 02, que manda na 03). Registre a contradição e pergunte ao usuário.

---

## 2. Ordem de execução

Siga as fases na ordem. **Não comece uma fase antes de terminar a anterior.** A SPEC-05 vale em todas as fases (todo commit segue o padrão dela).

### Fase 0 — Leitura
O repositório já começa com `README.md` (imagem de arquitetura no topo), `CLAUDE.md` e `docs/`. O primeiro commit leva esses arquivos como estão.

- [ ] Ler as 8 specs na ordem da seção 1.
- [ ] Ler `docs/registro-de-decisoes.md`.

### Fase 1 — Arquitetura (decidida)
A arquitetura foi decidida com o usuário e está em `docs/adr/` (ADR-0001 a ADR-0013), com um resumo e a estrutura de pastas em `docs/arquitetura.md`.
- [ ] Ler `docs/arquitetura.md` e as ADRs na ordem do `docs/adr/README.md`.
- [ ] Criar a estrutura do monorepo exatamente como em `docs/arquitetura.md`, com as versões da ADR-0002 (última estável de cada item; conferir de novo na hora).
- [ ] ADR com status "Em revisão" não vale: se aparecer uma, pare e pergunte ao usuário antes da parte que depende dela.

### Fase 2 — Back-end: domínio e testes obrigatórios
Specs: 01 e 04.
- [ ] Entidade Equipamento com os campos da SPEC-01 (e só eles).
- [ ] Regras RN-01 a RN-11.
- [ ] **T-01** (não cadastra sem nome) e **T-02** (alteração de status), passando.

### Fase 3 — Back-end: API
Spec: 02. Implemente nesta ordem, uma operação por branch/PR:
- [ ] RF-03 Cadastrar
- [ ] RF-01 Listar (ativos por padrão; desativados com `ativo=false`)
- [ ] RF-02 Buscar por id
- [ ] RF-04 Editar
- [ ] RF-05 Alterar status
- [ ] RF-06 Desativar
- [ ] RF-17 Reativar
- [ ] Formato de erro comum e códigos 400, 404, 409, 422

### Fase 4 — Back-end: testes extras
Spec: 04, nesta ordem:
- [ ] T-03 · T-04 · T-05 · T-06 · T-07 · T-08 · T-09
- [ ] T-10 (opcional, só se houver tempo)

### Fase 5 — Front-end
Spec: 03. Nesta ordem.
**Identidade visual:** siga a SPEC-06. Todos os valores ficam em `src/assets/tokens.css` (ADR-0011). O logotipo vem **só** dos arquivos oficiais listados na RF-32; nunca desenhe um.
- [ ] RF-07 Listagem em cards + estados da tela
- [ ] RF-08 Cor por status
- [ ] RF-09 Filtro em tempo real
- [ ] RF-10 Formulário de cadastro e edição
- [ ] RF-11 Alteração de status no card
- [ ] RF-12 Exclusão com confirmação
- [ ] RF-18 Filtro de situação (Ativos / Desativados)
- [ ] RF-19 Card desativado com "Reativar"
- [ ] RF-21 Filtros no endereço da página (ADR-0010)
- [ ] SPEC-06: tokens, fontes, logotipo, componentes, RF-28 a RF-31 (pode ser aplicada junto de cada item acima)

### Fase 6 — Entrega
Spec: 05.
- [ ] README final, mantendo a imagem `docs/imagens/arquitetura.png` no topo e completando o README inicial que já existe (como rodar, stack, decisões, link para as specs, evoluções futuras)
- [ ] Tutorial do avaliador "Como testar em 5 minutos" (SPEC-05, RF-20)
- [ ] Conferir CA-05.1 a CA-05.4
- [ ] **Não** criar a tag ainda: ela fica para o fim da Fase 8.

### Fase 7 — Documentação para quem vai avaliar (parte do agente)
Spec: 07. Nesta ordem: RF-37 (commits e skill smart-commit) → RF-38 (banco de dados) → RF-44 (diagrama de classes em PNG) → RF-39 (mapa das classes) → RF-40 (relato do agente). Respeite a RF-41: não reescreva os documentos já escritos pelo Claude. Ao terminar, pare e entregue o relatório.

### Fase 8 — Mesclagem e entrega
Só depois da revisão do usuário. RF-42 (seção "Para quem vai avaliar" no README) e RF-43 (consolidação). Por último, a tag de entrega (SPEC-05).

---

## 3. Regras para o agente de desenvolvimento

1. **Não invente.** Não crie campos, valores, endpoints, telas, regras ou mensagens que não estejam nas specs.
2. **Na dúvida, pare e pergunte.** Se algo não estiver nas specs, ou estiver ambíguo, pergunte ao usuário antes de decidir. Não preencha lacunas com suposições.
3. **Não altere specs sozinho.** Mudanças em specs precisam de aprovação do usuário e são registradas em `docs/registro-de-decisoes.md` (próximo ID livre: D-081).
4. **Cite os IDs.** Commits citam a spec (`[SPEC-02]`). Testes citam o critério na descrição (`CA-01.1`).
5. **Uma coisa por vez.** Siga a ordem das fases e das listas. Não adiante funcionalidades de fases seguintes.
6. **Fora do escopo** (não implemente): ordens de serviço, login, histórico de status, paginação, testes de front-end.

## 4. Atenção a armadilhas comuns
- "Desativado" **não é status**. É o campo `ativo` = não (RN-09). A lista de status tem exatamente 3 valores.
- "Excluir" **não apaga** o registro (RN-09, RF-06).
- Equipamento desativado **é visível** (consulta por id e `ativo=false`), mas editar, alterar status ou desativar de novo responde **422**. **404** é só para id inexistente (D-028).
- Reativar devolve o status de antes; recusa com **409** se o nome estiver em uso por outro ativo e **422** se já estiver ativo (RN-11).
- A edição (RF-04) **nunca** muda o status (RN-08).
- Nome único só entre **ativos**, ignorando maiúsculas, acentos e espaços nas pontas (RN-10).
- Os filtros rodam no **servidor**, com pausa de 300 ms na digitação e cancelamento da busca anterior (ADR-0010). O front-end não normaliza nomes.
- Status igual ao atual, alteração de desativado ou reativação de ativo → **422**; nome repetido → **409**; dado inválido → **400**; id inexistente → **404**.
- O campo `ativo` aparece nas respostas, mas **nunca** é aceito na entrada.
