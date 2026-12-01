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

## Como rodar e validar localmente

### 1. Configurar variáveis de ambiente

```powershell
Copy-Item .env.example .env
```

### 2. Subir tudo via Docker Compose (PostgreSQL + API + Front-end)

```powershell
# Sobe banco + back-end (porta 8080) + front-end Vite em modo dev (porta 5173)
docker compose --profile app up -d --build
docker compose --profile app ps
```

Você também pode subir serviços separadamente:
- Apenas banco: `docker compose up -d`
- Banco + API: `docker compose --profile api up -d --build`
- Apenas Front-end (com API rodando localmente ou em outro container): `docker compose --profile front up -d --build`

URLs disponíveis:
- **Aplicação Web (Front-end):** `http://localhost:5173`
- **Swagger UI (API):** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- Catálogo (leitura): `GET /api/decks`, `GET /api/decks/1`, `GET /api/decks/1/cards`, `GET /api/cards/1`
- Partidas: `POST /api/games`, `GET /api/games/{id}`, `POST /api/games/{id}/rounds`, `GET /api/games/{id}/history`

### 3. Rodar o Front-end localmente (sem Docker, com Node 20+)

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

Para rodar os testes e o build do front-end:

```powershell
# Localmente (com Node 20+ instalado)
cd frontend
npm test
npm run build

# Ou diretamente dentro do container Docker (sem precisar instalar Node localmente)
docker compose --profile front exec -T front npm test
docker compose --profile front exec -T front npm run build
```

### 4. Exemplos de chamada no PowerShell (`Invoke-RestMethod`)

```powershell
# 1. Criar nova partida (playerNickname e maxRounds são opcionais; padrão: "Anônimo" e 50 rodadas)
$game = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/games" `
  -ContentType "application/json" `
  -Body '{"deckId": 1, "playerNickname": "Alvaro", "maxRounds": 50}'
$game | ConvertTo-Json -Depth 6

# 2. Consultar estado atual (não expõe a carta do computador, apenas cpuCardCount)
Invoke-RestMethod -Method Get -Uri "http://localhost:8080/api/games/$($game.gameId)" | ConvertTo-Json -Depth 6

# 3. Jogar rodada na vez do JOGADOR (envia attributeId + expectedRoundNumber opcional contra duplo clique)
$round = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/games/$($game.gameId)/rounds" `
  -ContentType "application/json" `
  -Body '{"attributeId": 1, "expectedRoundNumber": 1}'
$round | ConvertTo-Json -Depth 6

# 4. Jogar rodada na vez do COMPUTADOR (omitir attributeId)
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/games/$($game.gameId)/rounds" `
  -ContentType "application/json" `
  -Body '{}' | ConvertTo-Json -Depth 6

# 5. Consultar histórico completo e estatísticas da partida
Invoke-RestMethod -Method Get -Uri "http://localhost:8080/api/games/$($game.gameId)/history" | ConvertTo-Json -Depth 6
```

### 5. Rodar os testes do Back-end (unitários + integração com PostgreSQL 16 real via Testcontainers)

Exige Java 21 e Docker Desktop aberto:

```powershell
cd backend
.\mvnw.cmd test
```

### 6. Encerrar o ambiente local

```powershell
docker compose --profile app down
```

---

## Limitações conhecidas do MVP

- **Sem autenticação/login:** jogadores são criados de forma anônima (com apelido opcional, padrão `"Anônimo"`).
- **IDs sequenciais:** partidas utilizam `BIGSERIAL` (1, 2, 3...), portanto qualquer pessoa que conheça o `id` consegue consultar ou jogar naquela partida. Autenticação e controle de acesso ficam planejados para a Fase 7.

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
- Cobertura com testes unitários puros (`GameEngineTest` + `CpuAttributeSelectorTest` + `TestDeckBuilder`), incluindo teste de invariantes simulando **250 partidas com limite padrão e 250 com limite alto (fim natural)**.

### Fase 4 — API de partida
- Criada a migration `V4__add_game_control_columns.sql` (sem alterar `V1`–`V3`) adicionando `max_rounds` (`10..200`), `round_count`, `finish_reason` (`CARDS_DEPLETED`, `TIE_ON_LAST_CARD`, `MAX_ROUNDS_REACHED`) e `version` (`@Version`) na tabela `games`;
- Mapeadas as entidades JPA `Player`, `Game`, `GameCardPile` e `GameRound` + respectivos repositórios;
- Implementados `GameService` (`@Transactional` por rodada, reconstruindo e persistindo `game_card_piles` na ordem exata de `position`) e `GameController` (`POST /api/games`, `GET /api/games/{id}`, `POST /api/games/{id}/rounds`, `GET /api/games/{id}/history`);
- Garantido que `GET /api/games/{id}` nunca expõe a mão do computador e que em empates (`DRAW`) `winnerFunFact` e `winnerFunFactSource` retornam `null`;
- Proteção contra duplo clique/concorrência (`@Version` + `expectedRoundNumber` opcional) retornando `409 Conflict` em `ProblemDetail`, além de `400` (validação/atributo inválido) e `404` (recurso inexistente);
- Cobertura com testes de integração Testcontainers (`GameApiIntegrationTest`), incluindo partida completa via API, 2 requisições paralelas em threads (`[200, 409]`) e preflight CORS `OPTIONS`.

### Fase 5 — Front-end
- Criado o projeto `/frontend` com React 19 + Vite + TypeScript + Tailwind CSS v4 + `react-router-dom` (dependências mínimas, sem biblioteca pesada de UI nem de estado);
- Cliente HTTP tipado (`src/api/types.ts` e `src/api/client.ts`) fiel aos DTOs reais e ao `/v3/api-docs` (incluindo `FinishReason`: `CARDS_DEPLETED`, `TIE_ON_LAST_CARD`, `MAX_ROUNDS_REACHED`), usando `VITE_API_URL` (`frontend/.env.example`), `ProblemDetail` e envio obrigatório de `expectedRoundNumber = roundCount + 1`;
- Implementadas todas as telas: Início (`HomePage` com apelido opcional, limite de rodadas `10..200` e "Continuar última partida" via `localStorage`), Mesa de jogo (`GameTable` com 5 atributos clicáveis, selo "menor vence" e botão "Ver jogada do computador"), Resultado da rodada (`RoundResultPanel` com flip 3D respeitando `prefers-reduced-motion`, destaque de Super Trunfo, "Você sabia?" ou aviso de empate com monte acumulado), Fim de partida (`GameFinished` com vencedor, motivo traduzido, estatísticas/tabela do `/history` e "Jogar de novo") e Galeria (`GalleryPage` com filtro por grupo e modal de detalhes);
- Utilitários testados para formatação pt-BR com unidade inteligente (`0,008 kg` → `8 g`, `125000 kg` → `125 t`, `135 cm` → `1,35 m`) e parser seguro de fontes (`parseSources` + `SourceLinks` com `target="_blank" rel="noopener noreferrer"`, múltiplas fontes por `" | "` e fallback sem URL);
- Visual ecológico (*mobile-first*, cores e ícones SVG próprios por grupo A–D) com fallback visual por grupo pronto para receber as imagens reais na Fase 6;
- Tratamento de loading, desabilitação de botões durante requisições e sincronização automática em conflito `409` (`GET /api/games/{id}`);
- Configurado serviço `front` no `docker-compose.yml` (`profiles: ["app", "front"]`) com `frontend/Dockerfile` em modo dev e polling no Vite para Windows/Docker, e 21 testes Vitest + Testing Library passando.

---

## Roadmap das fases

- [x] **Fase 0 — Planejamento:** regras, estrutura de pastas, `.env.example`, `README.md`, `docs/architecture.md` e `docker-compose.yml`.
- [x] **Fase 1 — Dados:** escolha do tema, lista das 32 cartas com fontes reais, modelo ER final, migrations Flyway (`V1`–`V3`) e validação no PostgreSQL 16.
- [x] **Fase 2 — Back-end base:** projeto Spring Boot 3, entidades JPA, repositórios, endpoints de leitura, Swagger UI, ProblemDetail e testes com Testcontainers.
- [x] **Fase 3 — Motor do jogo:** embaralhamento determinístico, resolução de rodada, empate, Super Trunfo configurável, `maxRounds`, seletores de CPU e testes unitários fortes.
- [x] **Fase 4 — API de partida:** migration `V4`, endpoints de `games`/`rounds`/`history`, concorrência `@Version` (409), validação `ProblemDetail`, CORS preflight e testes Testcontainers.
- [x] **Fase 5 — Front-end:** interface responsiva (*mobile-first*) com identidade ecológica, galeria, mesa de jogo, resultado da rodada, fim de partida e testes Vitest.
- [ ] **Fase 6 — Polimento:** imagens reais com licença livre e crédito, build de produção com Nginx, refinamento de animações/acessibilidade, prints no README e roteiro de demonstração.
- [ ] **Fase 7 — Extras (se houver tempo):** login, ranking, multiplayer 1x1, quiz bônus e deploy.
