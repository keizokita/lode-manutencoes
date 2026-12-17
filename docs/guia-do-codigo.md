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
*Seção preenchida pelo agente de desenvolvimento ao final da implementação, com os nomes e links reais: primeiro o diagrama de classes UML em PNG (SPEC-07, RF-44), depois o mapa das classes (RF-39).*
