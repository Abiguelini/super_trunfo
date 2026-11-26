# Eco Super Trunfo

Jogo de cartas educativo no estilo **Super Trunfo** com foco em **Meio Ambiente** (biodiversidade, clima, energia, água, resíduos e conservação).

**Objetivo duplo:**
1. Proporcionar uma partida divertida de Super Trunfo contra o computador.
2. Ensinar fatos ambientais reais e verificáveis a cada rodada, sempre com fonte citada (IUCN, ICMBio, INPE, MapBiomas, IBGE, IPCC, IRENA, entre outras).

---

## Stack tecnológica

- **Back-end:** Java 21, Spring Boot 3 (Web, Data JPA, Validation), Maven, `springdoc-openapi` (Swagger UI), JUnit 5 + Mockito.
- **Banco de dados:** PostgreSQL 16 + migrations com Flyway.
- **Front-end:** React + Vite + TypeScript + Tailwind CSS + Vitest.
- **Infra local:** Docker Compose (`postgres`, `api` e `front`).

---

## Regras do jogo (MVP)

- **Baralho:** 32 cartas organizadas em 4 grupos (`A`–`D`, 8 cartas por grupo: `A1` a `D8`), sendo `D1` a carta **Super Trunfo**.
- **Atributos:** 5 atributos numéricos por carta. Cada atributo define se o **maior** ou o **menor** valor vence (`higherWins`).
- **Modo inicial:** Jogador x Computador (baralho embaralhado e dividido igualmente: 16 cartas para cada lado).
- **Rodada:**
  - Na vez do jogador, ele escolhe um dos 5 atributos.
  - Na vez do computador, o jogador avança a rodada (*"Ver jogada do Computador"*) e o back-end escolhe o atributo do CPU e resolve aquela rodada.
  - Quem vence leva as cartas disputadas (mais eventuais cartas acumuladas de empates) para o final do seu monte.
- **Empate:** as cartas da rodada ficam acumuladas para a próxima disputa, e quem estava na vez continua escolhendo o atributo. Se um jogador empatar com sua **última carta**, ele perde a partida.
- **Super Trunfo (`D1`):** quem está com o Super Trunfo escolhe um atributo normalmente e o back-end aplica a regra automática — ele vence qualquer carta, **exceto** as do grupo configurável (`A1`–`A8` por padrão).
- **Aprendizado:** ao final de cada rodada, é exibido o bloco **"Você sabia?"** da carta vencedora com a fonte oficial do dado.

---

## Estrutura do monorepo

```text
supetrunfo/
├── .env.example          # Modelo de variáveis de ambiente (copiar para .env)
├── .gitignore            # Arquivos ignorados pelo Git
├── docker-compose.yml    # Infraestrutura local (PostgreSQL + profiles para API e Front)
├── README.md             # Documentação principal do projeto
├── docs/
│   └── architecture.md   # Regras detalhadas, decisões arquiteturais e contrato da API
├── backend/              # API Java 21 + Spring Boot 3 (a partir da Fase 2)
└── frontend/             # Interface React + Vite + Tailwind (a partir da Fase 5)
```

---

## Baralho MVP — Animais Ameaçados do Brasil

Todas as 32 cartas representam espécies oficialmente ameaçadas no Brasil segundo a **Portaria MMA nº 148/2022 (ICMBio)**, distribuídas em 4 grupos:
- **Grupo A — Mamíferos Terrestres (`A1`–`A8`)** *(vencem o Super Trunfo `D1`)*
- **Grupo B — Fauna Aquática e Marinha (`B1`–`B8`)**
- **Grupo C — Répteis e Peixes (`C1`–`C8`)**
- **Grupo D — Aves (`D1`–`D8`)**, com `D1` (**Ararinha-azul**) como **Super Trunfo**

### Os 5 atributos do baralho
1. **Peso médio (`average_weight_kg`, `kg`)** — Maior vence (`higher_wins = true`)
2. **Comprimento médio (`average_length_cm`, `cm`)** — Maior vence (`higher_wins = true`)
3. **Longevidade documentada (`lifespan_years`, `anos`)** — Maior vence (`higher_wins = true`). Registra a **média em vida livre** ou o **máximo documentado em cativeiro / vida livre**, sempre explicitado no campo `source` de cada valor.
4. **Filhotes por ninhada/postura (`offspring_per_litter`, `filhotes/ovos`)** — **Menor vence** (`higher_wins = false`): espécies com menos filhotes por ciclo têm recuperação populacional mais lenta.
5. **Nível de ameaça (`threat_level`, escala `1–4` da Portaria MMA nº 148/2022)** — Maior vence (`higher_wins = true`): `1=VU`, `2=EN`, `3=CR`, `4=EW`.

A tabela completa com todas as 32 cartas, faixas originais e URLs de referência está em `docs/fontes.md`.

---

## Como rodar e validar localmente (até a Fase 2)

1. Crie o arquivo `.env` a partir do modelo:

```powershell
Copy-Item .env.example .env
```

2. Suba o PostgreSQL 16 + API Spring Boot 3 via Docker Compose (o Flyway aplica automaticamente `V1`, `V2` e `V3` ao subir a API):

```powershell
# Se você aplicou V1-V3 manualmente via psql na Fase 1, limpe o volume antes:
docker compose down -v

# Sobe postgres + api (compila e empacota dentro do Docker)
docker compose --profile api up -d --build
docker compose ps
```

3. Teste os endpoints de leitura da **Fase 2** e o **Swagger UI**:
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - OpenAPI JSON: `http://localhost:8080/v3/api-docs`
   - Listar baralhos: `GET http://localhost:8080/api/decks`
   - Detalhes do baralho + 5 atributos: `GET http://localhost:8080/api/decks/1`
   - Listar as 32 cartas ordenadas (com 5 atributos cada): `GET http://localhost:8080/api/decks/1/cards`
   - Consultar 1 carta: `GET http://localhost:8080/api/cards/1`
   - Conferir erro RFC 7807 (`ProblemDetail` 404): `GET http://localhost:8080/api/cards/99999`

4. Rodar todos os testes (unitários + integração com **PostgreSQL 16 real via Testcontainers**, exige apenas Java 21 + Docker Desktop aberto):

```powershell
cd backend
.\mvnw.cmd test
```

5. Para encerrar o ambiente local:

```powershell
docker compose --profile api down
```

---

## Definição de pronto (por fase)

Uma fase só é considerada concluída quando atender a todos os critérios abaixo:
- Compila sem erros;
- Todos os testes passam;
- Roda corretamente via `docker compose up`;
- `README.md` atualizado com o que foi feito e como testar.

---

## O que foi feito até agora

### Fase 0 — Planejamento
- Criada a estrutura inicial do monorepo (`/backend`, `/frontend`, `/docs`);
- Configurados `.env.example` e `.gitignore` (sem senhas/chaves no código ou no Git);
- Configurado `docker-compose.yml` com PostgreSQL 16 (`healthcheck`) ativo por padrão e `api`/`front` prontos sob `profiles`;
- Documentadas as regras fechadas da partida e o contrato inicial da API em `docs/architecture.md`;
- Inicializado o repositório Git com commits no padrão Conventional Commits.

### Fase 1 — Dados
- Definido o baralho **Animais Ameaçados do Brasil** (32 cartas, 5 atributos, 100% aderente à Portaria MMA nº 148/2022);
- Documentadas todas as fontes com URLs completas, faixas originais (`PM`) e notas sobre fontes secundárias em `docs/fontes.md`;
- Adicionado o diagrama ER final em Mermaid (com `NUMERIC(16,4)`) em `docs/architecture.md`;
- Criadas e validadas no PostgreSQL 16 as migrations Flyway `V1`, `V2` e `V3` em `backend/src/main/resources/db/migration/`.

### Fase 2 — Back-end base (somente leitura)
- Inicializado o projeto Java 21 + Spring Boot 3.4.5 + Maven Wrapper (`mvnw` / `mvnw.cmd`) e `backend/Dockerfile`;
- Mapeadas as entidades JPA do catálogo (`Deck`, `Attribute`, `Card`, `CardAttributeValue`) com `ddl-auto=validate`, `open-in-view=false` e `@JdbcTypeCode(SqlTypes.CHAR)` para compatibilidade com `CHAR(1)` do PostgreSQL;
- Implementados os endpoints de leitura (`GET /api/decks`, `GET /api/decks/{id}`, `GET /api/decks/{id}/cards`, `GET /api/cards/{id}`) usando Java `record` DTOs, `JOIN FETCH` em consulta única e ordenação por código da carta + `display_order`;
- Padronizados os erros 404/400 em RFC 7807 (`ProblemDetail`), habilitados CORS configurável por variável de ambiente e Swagger UI (`/swagger-ui.html`);
- Criados testes unitários (JUnit 5 + Mockito) e testes de integração com **PostgreSQL 16 real (Testcontainers)** validando migrations `V1`–`V3`, contagem exata de 1 query SQL no `JOIN FETCH`, `C7 = 0.0080` e respostas `ProblemDetail`.

### Fase 3 — Motor do jogo (lógica pura)
- Criados os enums e objetos de estado em memória (`TurnOwner`, `RoundResult`, `GameStatus`, `GameState` com `Deque<Card>` FIFO e `RoundOutcome`);
- Implementado o `GameEngine` puro (testável sem banco) com:
  - Embaralhamento determinístico com `Random` injetado e distribuição igualitária (`16` e `16`);
  - Regra configurável do Super Trunfo (`D1` perde para o grupo configurado no baralho — padrão `A` — e vence os demais);
  - Comparação com `BigDecimal.compareTo` respeitando `higherWins` (`offspring_per_litter` com menor vence);
  - Empate simples/consecutivo com ordem exata de retorno ao vencedor (`tiePile` → carta própria → carta do adversário) e derrota ao empatar sem cartas restantes;
  - Limite configurável `maxRounds` (padrão `50`), encerrando por maior quantidade de cartas na mão (ou `winner = null` se igual);
  - Validações de turno, partida encerrada e pertencimento do `attributeId` ao baralho;
- Implementadas as estratégias do computador (`RelativeBestCpuSelector` por ranking no baralho e `RandomCpuSelector` com seed);
- Cobertura com testes unitários puros (`GameEngineTest` + `CpuAttributeSelectorTest` + `TestDeckBuilder`), incluindo teste de invariantes simulando **250 partidas completas**.

---

## Roadmap das fases

- [x] **Fase 0 — Planejamento:** regras, estrutura de pastas, `.env.example`, `README.md`, `docs/architecture.md` e `docker-compose.yml`.
- [x] **Fase 1 — Dados:** escolha do tema, lista das 32 cartas com fontes reais, modelo ER final, migrations Flyway (`V1`–`V3`) e validação no PostgreSQL 16.
- [x] **Fase 2 — Back-end base:** projeto Spring Boot 3, entidades JPA, repositórios, endpoints de leitura, Swagger UI, ProblemDetail e testes com Testcontainers.
- [x] **Fase 3 — Motor do jogo:** embaralhamento determinístico, resolução de rodada, empate, Super Trunfo configurável, `maxRounds`, seletores de CPU e testes unitários fortes (incluindo 250 partidas de invariantes).
- [ ] **Fase 4 — API de partida:** endpoints de `games` e `rounds`, estratégia do computador e erros em RFC 7807 (`ProblemDetail`).
- [ ] **Fase 5 — Front-end:** 5 telas responsivas (*mobile-first*) com identidade ecológica consumindo a API.
- [ ] **Fase 6 — Polimento:** animações, tratamento de erros, acessibilidade, prints no README e roteiro de demonstração.
- [ ] **Fase 7 — Extras (se houver tempo):** login, ranking, multiplayer 1x1, quiz bônus e deploy.
