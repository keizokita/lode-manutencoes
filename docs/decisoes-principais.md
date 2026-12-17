# Decisões principais

Resumo para quem vai avaliar: as 10 decisões que mais definem o projeto, com o que foi descartado e por quê.
O histórico completo (D-001 a D-080, com cada rodada de debate) está em [`registro-de-decisoes.md`](registro-de-decisoes.md), e as decisões de arquitetura em [`adr/`](adr/README.md).

## Linha do tempo
| Passo | O que foi decidido | Resultado |
|---|---|---|
| 1 | Formato das specs e regras do domínio | SPEC-00 a SPEC-05 |
| 2 | Arquitetura | ADR-0001 a ADR-0013 |
| 3 | Identidade visual | SPEC-06 |
| 4 | Documentação para quem vai avaliar | SPEC-07 e estes guias |
| — | Implementação | feita por um agente de IA, seguindo as specs na ordem |
| — | Melhorias pedidas depois de ver a tela pronta (D-063 a D-070) | cinco tipos novos, filtro por status, calendário próprio e animações, registrados nas specs antes do código |

Cada passo foi debatido antes de aprovado. Combinamos uma regra para manter o ritmo: proposta não comentada pelo usuário conta como aprovada, e fica registrada assim.

## As 10 decisões

| # | Decisão | Descartado | Por quê |
|---|---|---|---|
| 1 | **Specs antes do código (SDD)**, numeradas por ordem de dependência (D-001 a D-006) | Começar pelo código | Cada regra tem um ID que aparece na spec e no teste, e cada commit cita a spec que o pediu. Assim dá para rastrear o código até o requisito |
| 2 | **Só o que as atividades pedem**: ordens de serviço ficam fora (D-007) | Criar a entidade `OrdemServico` | Nenhuma atividade pede, e o status "Manutenção Necessária" já cobre a necessidade de manutenção |
| 3 | **Alteração de status livre**, recusando valor inexistente ou igual ao atual, e só por uma operação própria (D-009, D-014) | Máquina de estados; status mudando na edição geral | Regra simples e testável, num lugar só |
| 4 | **Exclusão lógica** com o campo `ativo`, filtro de desativados e reativação (D-025, D-027, D-028) | Apagar o registro; "Desativado" como 4º status | Preserva o histórico sem misturar "como o equipamento está" com "se ainda está em uso" |
| 5 | **Nome único entre ativos**, ignorando maiúsculas e acentos, garantido por índice parcial no banco (D-026, D-035) | Nomes repetidos; checar só no código | Evita duas "Bomba submersa" sem saber qual está crítica; o índice resiste a requisições simultâneas |
| 6 | **Validação em duas camadas**: Bean Validation no DTO e regras dentro da entidade (D-034) | Validar só num dos lugares | O DTO devolve a lista de campos do erro 400; a entidade garante a regra e é testada sem subir o Spring |
| 7 | **Códigos HTTP com significado** (400, 404, 409, 422) e um formato de erro único (D-015, D-038) | Tudo como 400; formato padrão do Spring | A tela sabe se o problema é dado inválido, conflito ou regra de negócio |
| 8 | **Filtros no servidor**, com pausa de digitação, cancelamento e filtros no endereço da página (D-048) | Filtrar no navegador (era a D-040) | A regra de comparação ficaria duplicada em Java e TypeScript. **Exemplo de decisão revista:** foi aprovada, questionada e trocada |
| 9 | **Última versão estável de tudo**, com Flyway e Docker Compose subindo o sistema com um comando (D-036, D-042, D-045) | Java 25 LTS; criar tabelas pelo Hibernate; instalar tudo à mão | Stack atual e reproduzível. O custo, registrado, é que o Java 27 não é LTS |
| 10 | **Identidade visual da LODE**, tirada do site e do Instagram da empresa: roxo, ciano, Montserrat, arco de "loading" (D-044, D-050 a D-056) | Visual genérico | A tela conversa com quem vai avaliar, e cada cor tem contraste conferido |
