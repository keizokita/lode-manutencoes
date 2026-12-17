<!-- A imagem de arquitetura fica sempre no topo deste README (D-049). Atualize-a em docs/imagens/ se a arquitetura mudar. -->
![Arquitetura — Lode Manutenções](docs/imagens/arquitetura.png)

# Lode Manutenções — gestão de equipamentos de poços artesianos

Teste técnico para Desenvolvedor Júnior (Java + Spring Boot, Vue 3, PostgreSQL).
Módulo para cadastrar equipamentos, acompanhar o status de cada um (Operacional, Manutenção Necessária, Crítico) e indicar quais precisam de manutenção.

## Como o projeto foi feito
Desenvolvimento orientado a especificações (SDD): **spec → arquitetura → código**.
- Especificações: [`docs/specs/`](docs/specs/README.md)
- Decisões de arquitetura (ADRs): [`docs/adr/`](docs/adr/README.md)
- Visão geral e estrutura de pastas: [`docs/arquitetura.md`](docs/arquitetura.md)
- Registro de todas as decisões e motivos: [`docs/registro-de-decisoes.md`](docs/registro-de-decisoes.md)

## Stack
Java 27 · Spring Boot 4.2 · PostgreSQL 19 · Flyway · Vue 3.5 · Vite 8 · TypeScript · Docker Compose

## Principais decisões
| Decisão | Motivo |
|---|---|
| "Excluir" desativa, sem apagar ([D-025 e D-027](docs/registro-de-decisoes.md)) | O registro do equipamento não se perde, e ele pode ser reativado com o status de antes |
| Nome único só entre ativos, garantido pelo banco ([ADR-0005](docs/adr/0005-unicidade-do-nome-entre-ativos.md)) | Uma bomba nova pode herdar o nome da que foi desativada, e duas requisições simultâneas não criam nomes repetidos |
| Regras dentro da entidade ([ADR-0004](docs/adr/0004-validacao-em-duas-camadas.md)) | Os testes obrigatórios rodam em milissegundos, sem subir o Spring |
| Filtros no servidor ([ADR-0010](docs/adr/0010-onde-rodam-os-filtros.md)) | A regra de comparar nomes existe num lugar só |

## Como rodar

### Com Docker (recomendado)
Precisa só do Docker com o Compose.

```bash
docker compose up --build
```

| O quê | Endereço |
|---|---|
| Tela | http://localhost:5173 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| PostgreSQL | `localhost:5432` (banco `manutencoes`, usuário e senha `lode`) |

O back-end leva alguns segundos para responder depois que os contêineres sobem. Se a tela abrir antes disso, use o botão "Tentar novamente".

**Porta em uso?** Crie um arquivo `.env` na raiz com as portas que quiser:
```
DB_PORT=5434
BACKEND_PORT=8082
FRONTEND_PORT=5174
```

Para parar: `docker compose down`. Para apagar também os dados: `docker compose down -v`.

### Sem Docker
Precisa de Java 27, Node.js 26 e PostgreSQL 19.

1. Crie o usuário e o banco no PostgreSQL:
   ```sql
   CREATE USER lode WITH PASSWORD 'lode';
   CREATE DATABASE manutencoes OWNER lode;
   ```
2. Suba o back-end. O Flyway cria as tabelas:
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```
3. Em outro terminal, suba o front-end e abra http://localhost:5173:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

Para usar outro banco, defina `DB_URL`, `DB_USER` e `DB_PASSWORD` antes do passo 2. Também dá para subir só o banco no Docker, com `docker compose up db`, e pular o passo 1.

## Testes unitários com JUnit (Atividade 3)
A atividade pede dois testes. Eles chamam a entidade `Equipamento` direto, sem subir o Spring nem o banco:

| O que a atividade pede | Teste | Cenários |
|---|---|---|
| Não cadastrar equipamento sem nome | [`EquipamentoCadastroTest`](backend/src/test/java/br/com/lode/manutencoes/equipamento/domain/EquipamentoCadastroTest.java) (T-01) | nome nulo, vazio e só com espaços |
| Alteração de status funciona | [`EquipamentoStatusTest`](backend/src/test/java/br/com/lode/manutencoes/equipamento/domain/EquipamentoStatusTest.java) (T-02) | troca válida, mesmo status, status nulo e valor fora da lista |

**Com Java 27:**
```bash
cd backend
./mvnw test -Dtest='EquipamentoCadastroTest,EquipamentoStatusTest'
```

**Só com Docker**, a partir da raiz do projeto:
```bash
docker run --rm -v "$PWD/backend":/projeto:ro eclipse-temurin:27-jdk \
  sh -c "cp -r /projeto /tmp/app && cd /tmp/app && ./mvnw test -Dtest='EquipamentoCadastroTest,EquipamentoStatusTest'"
```
**Esperado:** `Tests run: 7, Failures: 0, Errors: 0` e `BUILD SUCCESS`.

**Para ver um teste proteger a regra:** em [`Equipamento.java`](backend/src/main/java/br/com/lode/manutencoes/equipamento/domain/Equipamento.java), apague o `if (novoStatus == status)` com o seu bloco e rode de novo. O T-02 falha no cenário do mesmo status. Para desfazer, use `git restore backend/src/main` na raiz do projeto.

Há outros testes além dos dois pedidos. Para rodar todos, veja o [passo 9](#9-rodar-os-testes).

## Como testar em 5 minutos
Cada passo pode ser feito no Swagger UI ou no terminal, com `curl`. Os exemplos supõem o banco vazio, em que o primeiro equipamento recebe o id 1.

### 1. Subir tudo
```bash
docker compose up --build -d
```
**Esperado:** a tela abre em http://localhost:5173 com "Nenhum equipamento cadastrado", e o Swagger UI abre em http://localhost:8080/swagger-ui.html com as sete operações.

### 2. Cadastrar um equipamento (RF-03)
No Swagger UI, abra `POST /api/equipamentos`, clique em "Try it out" e envie:
```json
{
  "nome": "Bomba submersa poço 3",
  "tipo": "BOMBA",
  "dataInstalacao": "2024-03-15",
  "status": "OPERACIONAL"
}
```
```bash
curl -i -X POST http://localhost:8080/api/equipamentos \
  -H 'Content-Type: application/json' \
  -d '{"nome": "Bomba submersa poço 3", "tipo": "BOMBA", "dataInstalacao": "2024-03-15", "status": "OPERACIONAL"}'
```
**Esperado:** `201`, com `"id": 1` e `"ativo": true`.

### 3. Listar (RF-01) e buscar por id (RF-02)
```bash
curl -i 'http://localhost:8080/api/equipamentos?nome=POCO'
curl -i http://localhost:8080/api/equipamentos/1
```
**Esperado:** `200` nas duas. A lista encontra "poço" mesmo com maiúsculas e sem acento.

### 4. Alterar o status (RF-05)
Envie o mesmo comando duas vezes:
```bash
curl -i -X PATCH http://localhost:8080/api/equipamentos/1/status \
  -H 'Content-Type: application/json' \
  -d '{"status": "CRITICO"}'
curl -i -X PATCH http://localhost:8080/api/equipamentos/1/status \
  -H 'Content-Type: application/json' \
  -d '{"status": "CRITICO"}'
```
**Esperado:** `200` na primeira, com `"status": "CRITICO"`. Na segunda, `422` com "O equipamento já está com este status".

### 5. Tentar cadastrar sem nome
```bash
curl -i -X POST http://localhost:8080/api/equipamentos \
  -H 'Content-Type: application/json' \
  -d '{"nome": "", "tipo": "BOMBA", "dataInstalacao": "2024-03-15"}'
```
**Esperado:** `400`, e a lista `campos` traz `nome` com "O nome é obrigatório".

### 6. Tentar repetir um nome
```bash
curl -i -X POST http://localhost:8080/api/equipamentos \
  -H 'Content-Type: application/json' \
  -d '{"nome": "BOMBA SUBMERSA POCO 3", "tipo": "BOMBA", "dataInstalacao": "2024-03-15"}'
```
**Esperado:** `409` com "Já existe um equipamento ativo com este nome", porque a comparação ignora maiúsculas e acentos.

### 7. Desativar (RF-06), ver os desativados e reativar (RF-17)
```bash
curl -i -X DELETE http://localhost:8080/api/equipamentos/1
curl -i 'http://localhost:8080/api/equipamentos?ativo=false'
curl -i -X PATCH http://localhost:8080/api/equipamentos/1/reativar
```
**Esperado:** `204` sem corpo; depois `200` com o equipamento e `"ativo": false`; por fim `200` com `"ativo": true` e o status `CRITICO` de antes.

### 8. Conferir a tela
Abra http://localhost:5173:
1. O card da bomba aparece com a faixa e o selo em vermelho e o texto "Crítico".
2. Em "Alterar status", escolha "Operacional". **Esperado:** o card fica verde sem recarregar a página.
3. Em "Novo equipamento", cadastre um "Painel solar" do tipo Painel. Depois digite `bom` na busca. **Esperado:** só a bomba continua visível.
4. Apague a busca, clique em "Excluir" no painel e confirme. **Esperado:** ele sai da lista.
5. Clique em "Desativados". **Esperado:** o painel aparece em cinza, só com a ação "Reativar".

### 9. Rodar os testes
```bash
cd backend
./mvnw test
```
**Esperado:** `Tests run: 58, Failures: 0, Errors: 0`. Precisa do Java 27. Os testes de API usam um PostgreSQL temporário no Docker; sem Docker, só eles são pulados.

## Para quem vai avaliar
Oito tópicos, em guias curtos, mostram o que foi feito, como e por quê:

1. [Commits](docs/commits.md): o padrão das mensagens, a contagem por área e a skill que organiza os commits.
2. [Modelo do banco](docs/banco-de-dados.md): a tabela, as regras de cada coluna e o índice de nome único.
3. [Principais decisões técnicas](docs/decisoes-principais.md): as 10 escolhas que definem o projeto e o que foi descartado.
4. [Prompts e raciocínio](docs/prompts/README.md): como a IA foi conduzida e o relato do agente que escreveu o código.
5. [Specs e seus nomes](docs/specs/README.md#para-quem-vai-avaliar): o que é SDD, por que esses nomes e o que significa cada ID.
6. [Como acessar o banco](docs/banco-de-dados.md#como-acessar): o comando `psql`, os dados para o DBeaver e consultas prontas.
7. [Principais classes](docs/guia-do-codigo.md#onde-estão-as-principais-classes): o diagrama de classes e o mapa com links para o código.
8. [Organização das pastas](docs/guia-do-codigo.md#por-que-o-back-end-está-organizado-assim): o motivo da estrutura do back-end e do front-end.

![Modelo do banco](docs/imagens/modelo-banco.png)

## Evoluções futuras
- Ordens de serviço ligadas aos equipamentos.
- Busca por nome indexada com `pg_trgm`, para listas muito grandes.
