# ADR-0007 — Documentação da API gerada do código

**Status:** Aprovada · **Data:** 17/12/2026 · **Decisão no registro:** D-037 · **Pendência resolvida:** AQ-03
**Specs relacionadas:** SPEC-02

## Contexto
O contrato está nas tabelas da SPEC-02 (D-010). Falta decidir como o avaliador consulta e testa a API.

## Decisão
- springdoc-openapi (na versão compatível com o Spring Boot da ADR-0002) gera a documentação OpenAPI a partir do código.
- Swagger UI disponível em `/swagger-ui.html` para testar as operações no navegador.
- Os controllers recebem descrições curtas citando os IDs da SPEC-02 (ex.: "RF-03 — Cadastrar equipamento").
- A SPEC-02 continua sendo a fonte da verdade: se o Swagger divergir dela, o código está errado.

## Alternativas consideradas
- Escrever o OpenAPI à mão antes e gerar o código (contract-first): mais trabalho e mais ferramentas, sem ganho para sete operações.

## Consequências
**Positivas**
- O avaliador testa a API sem instalar nada além do navegador.
- Documentação sempre igual ao código.

**Negativas / cuidados**
- Uma dependência a mais no back-end.
