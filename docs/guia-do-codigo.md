# Guia do código

Para quem vai avaliar: como o código está organizado, por que foi organizado assim e onde está cada peça principal.
A estrutura completa de pastas está em [`arquitetura.md`](arquitetura.md); as decisões formais, nas ADR-0003 e ADR-0011.

## Por que o back-end está organizado assim
```
br.com.lode.manutencoes
├── equipamento/        tudo sobre equipamentos, num lugar só
│   ├── controller/     entrada HTTP
│   ├── service/        orquestra as operações
│   ├── domain/         entidade e regras de negócio
│   ├── repository/     acesso ao banco
│   ├── dto/            dados de entrada e saída
│   └── exception/      erros com significado
└── shared/error/       o que vale para todas as funcionalidades
```

- **Pacote por funcionalidade, com camadas dentro.** Tudo de "equipamento" fica junto. Se surgir "ordem de serviço" (uma evolução futura), ela ganha a pasta `ordemservico/` ao lado, com as mesmas camadas, sem misturar com o que existe.
- **Camadas clássicas (controller → service → repository).** É a estrutura que qualquer avaliador Java reconhece na hora. A arquitetura hexagonal foi considerada e descartada: seria exagero para uma entidade (ADR-0003).
- **As regras ficam na entidade, não no service.** `Equipamento` sabe se pode mudar de status, desativar ou reativar. Por isso os testes obrigatórios rodam em milissegundos, sem subir o Spring (ADR-0004).
- **`shared/error` separado.** O tratamento de erros vale para qualquer funcionalidade e transforma exceções no formato único da SPEC-02 (ADR-0008).
- **Os testes espelham as pastas** (`domain/`, `service/`, `api/`). O teste de cada regra fica fácil de achar.

## Por que o front-end está organizado assim
```
src/
├── components/   o que aparece na tela (cards, formulário, filtros)
├── composables/  estado e lógica (useEquipamentos)
├── services/     conversa com a API (axios)
├── types/        tipos que espelham o contrato da SPEC-02
├── utils/        funções pequenas (datas, filtros no endereço)
├── constants/    textos e cores de tipo e status
└── assets/       tokens visuais (SPEC-06) e logotipo
```

- **Componentes só desenham.** Não chamam a API nem guardam regras; recebem dados e emitem eventos.
- **Um composable concentra o estado.** `useEquipamentos` cuida da lista, do carregamento, dos erros e dos filtros. Com uma tela só, isso basta; o Pinia foi descartado (ADR-0011).
- **A API num lugar só.** `services/api.ts` tem a única instância do axios e converte os erros da SPEC-02 em mensagens para a tela.
- **O visual num lugar só.** Cores, fontes e espaçamentos ficam em `assets/tokens.css`. Trocar a identidade visual é trocar um arquivo (SPEC-06).
- **Sem bibliotecas de componentes, rotas ou estado.** Menos dependências, e o código mostra o Vue de verdade.

## Onde estão as principais classes
### Diagrama de classes do back-end
![Diagrama de classes do back-end](imagens/diagrama-classes.png)

As regras de negócio estão nos métodos da entidade `Equipamento`; o service só orquestra (ADR-0004). Getters e métodos privados ficaram de fora. Fonte: [`diagrama-classes.mmd`](imagens/diagrama-classes.mmd).

### Back-end
| Arquivo | O que faz | Origem |
|---|---|---|
| [`Equipamento.java`](../backend/src/main/java/br/com/lode/manutencoes/equipamento/domain/Equipamento.java) | A entidade e as regras: validar dados, alterar status, desativar e reativar | SPEC-01, ADR-0004 |
| [`NomeNormalizador.java`](../backend/src/main/java/br/com/lode/manutencoes/equipamento/domain/NomeNormalizador.java) | Tira acentos, maiúsculas e espaços das pontas, para comparar nomes | RN-10, ADR-0005 |
| [`EquipamentoService.java`](../backend/src/main/java/br/com/lode/manutencoes/equipamento/service/EquipamentoService.java) | Orquestra as 7 operações e confere se o nome já está em uso | SPEC-02, ADR-0003 |
| [`EquipamentoController.java`](../backend/src/main/java/br/com/lode/manutencoes/equipamento/controller/EquipamentoController.java) | Os endpoints de `/api/equipamentos`, com a documentação do Swagger | SPEC-02 |
| [`EquipamentoRepository.java`](../backend/src/main/java/br/com/lode/manutencoes/equipamento/repository/EquipamentoRepository.java) | As consultas ao banco, incluindo os filtros da lista | ADR-0010 |
| [`EquipamentoCadastroRequest.java`](../backend/src/main/java/br/com/lode/manutencoes/equipamento/dto/EquipamentoCadastroRequest.java) | Dados de entrada do cadastro, com a primeira camada de validação | ADR-0004, ADR-0009 |
| [`TratadorGlobalDeErros.java`](../backend/src/main/java/br/com/lode/manutencoes/shared/error/TratadorGlobalDeErros.java) | Transforma exceções em respostas 400, 404, 409, 422 e 500, num formato único | SPEC-02, ADR-0008 |
| [`V1__cria_tabela_equipamento.sql`](../backend/src/main/resources/db/migration/V1__cria_tabela_equipamento.sql) | Cria a tabela e o índice de nome único entre ativos | ADR-0005, ADR-0006 |
| [`EquipamentoStatusTest.java`](../backend/src/test/java/br/com/lode/manutencoes/equipamento/domain/EquipamentoStatusTest.java) | Teste obrigatório da alteração de status (T-02), sem subir o Spring | SPEC-04 |
| [`EquipamentoApiTest.java`](../backend/src/test/java/br/com/lode/manutencoes/equipamento/api/EquipamentoApiTest.java) | Testa a API inteira com um PostgreSQL real (T-10) | SPEC-04, ADR-0013 |

### Front-end
| Arquivo | O que faz | Origem |
|---|---|---|
| [`App.vue`](../frontend/src/App.vue) | Monta a tela: filtros, lista, estados vazios e janelas | SPEC-03 |
| [`useEquipamentos.ts`](../frontend/src/composables/useEquipamentos.ts) | Estado da tela: lista, filtros, carregamento, avisos e operações | ADR-0010, ADR-0011 |
| [`api.ts`](../frontend/src/services/api.ts) | Única parte que chama a API; converte os erros para a tela | SPEC-02, ADR-0011 |
| [`urlFiltros.ts`](../frontend/src/utils/urlFiltros.ts) | Lê e grava os filtros no endereço da página | RF-21 |
| [`EquipamentoCard.vue`](../frontend/src/components/EquipamentoCard.vue) | O card: cor por status, alteração de status e ações | RF-07, RF-08, RF-11 |
| [`EquipamentoForm.vue`](../frontend/src/components/EquipamentoForm.vue) | Janela de cadastro e edição, com os erros da API em cada campo | RF-10 |
| [`rotulos.ts`](../frontend/src/constants/rotulos.ts) | Textos de tipo e status, e as cores de cada status | SPEC-02, RF-08 |
| [`tokens.css`](../frontend/src/assets/tokens.css) | Todas as cores, fontes, espaços e durações | SPEC-06 |
