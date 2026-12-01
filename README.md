# Eco Super Trunfo

Jogo de cartas educativo no estilo **Super Trunfo** focado em **biodiversidade e conservação ambiental do Brasil**.

**Objetivo duplo:**
1. Proporcionar uma partida divertida de Super Trunfo contra o computador (nos modos **Fácil** e **Normal**).
2. Ensinar dados científicos reais e verificáveis da fauna brasileira ameaçada de extinção (**Portaria MMA nº 148/2022 — ICMBio**), exibindo curiosidades (*"Você sabia?"*) com links oficiais a cada rodada.

---

## Arquitetura

```mermaid
flowchart LR
    Browser["Navegador do Jogador<br/>(Desktop / Mobile 360px+)"]
    FrontDev["Front-end Dev<br/>React 19 + Vite + Tailwind<br/>(localhost:5173)"]
    FrontProd["Front-end Prod<br/>Build estático + Nginx<br/>(localhost:8081)"]
    API["Back-end API REST<br/>Java 21 + Spring Boot 3.4<br/>(localhost:8080)"]
    Engine["GameEngine (Java puro)<br/>+ CpuAttributeSelector<br/>(EASY / NORMAL)"]
    DB["PostgreSQL 16<br/>+ Flyway (V1 a V6)"]

    Browser -->|"HTTP (dev)"| FrontDev
    Browser -->|"HTTP (prod)"| FrontProd
    Browser -->|"REST JSON / ProblemDetail<br/>(VITE_API_URL)"| API
    API --> Engine
    API -->|"JPA / Hibernate<br/>(@Version + @Transactional)"| DB
```

### Estrutura do monorepo

```text
supetrunfo/
├── .env.example          # Modelo de variáveis de ambiente (copiar para .env)
├── .gitignore            # Arquivos ignorados pelo Git
├── docker-compose.yml    # PostgreSQL 16 + profiles (api, front, app, prod)
├── README.md             # Documentação principal e roteiro de demonstração
├── docs/
│   ├── architecture.md   # Regras, modelo ER (Mermaid) e contrato REST
│   ├── fontes.md         # Tabela das 32 cartas com faixas e URLs oficiais
│   ├── imagens.md        # Créditos, licenças livres e origens no Wikimedia Commons
│   └── screenshots/      # Prints das telas da aplicação
├── backend/              # API Java 21 + Spring Boot 3 + Flyway (V1–V6) + Testcontainers
└── frontend/             # React 19 + Vite + TypeScript + Tailwind v4 + Vitest + Nginx prod
```

---

## Regras do jogo e Baralho MVP

Baralho **Animais Ameaçados do Brasil** — 32 espécies oficiais da **Portaria MMA nº 148/2022**:
- **Grupo A — Mamíferos Terrestres (`A1`–`A8`)** *(vencem o Super Trunfo `D1`)*
- **Grupo B — Fauna Aquática e Marinha (`B1`–`B8`)**
- **Grupo C — Répteis e Peixes (`C1`–`C8`)**
- **Grupo D — Aves (`D1`–`D8`)**, sendo `D1` (**Ararinha-azul**) o **Super Trunfo**

### Os 5 atributos
1. **Peso médio (`average_weight_kg`, `kg`)** — Maior vence (`higher_wins = true`). No front, exibido com unidade inteligente (`0,008 kg` → `8 g`; `125000 kg` → `125 t`).
2. **Comprimento médio (`average_length_cm`, `cm`)** — Maior vence (`higher_wins = true`). Acima de `100 cm`, formatado em metros (`135 cm` → `1,35 m`).
3. **Longevidade documentada (`lifespan_years`, `anos`)** — Maior vence (`higher_wins = true`), especificando média em vida livre ou máximo documentado na fonte de cada valor.
4. **Filhotes por ninhada/postura (`offspring_per_litter`, `filhotes/ovos`)** — **Menor vence** (`higher_wins = false`): espécies com menos filhotes por ciclo têm recuperação populacional mais lenta.
5. **Nível de ameaça (`threat_level`, escala `1–4` MMA 148/2022)** — Maior vence (`higher_wins = true`): `1 = VU`, `2 = EN`, `3 = CR`, `4 = EW`.

### Regras da partida
- 32 cartas embaralhadas e divididas igualmente (`16` para o jogador, `16` para o computador).
- **Dificuldade do computador:** `NORMAL` (padrão — `RelativeBestCpuSelector`, escolhe o atributo que vence mais cartas do baralho) ou `EASY` (`RandomCpuSelector`, escolha aleatória).
- **Empate:** as duas cartas acumulam no monte de empate e quem estava na vez continua escolhendo. Quem empatar sem cartas restantes perde (`TIE_ON_LAST_CARD`).
- **Super Trunfo (`D1`):** vence qualquer carta, exceto as do Grupo `A`, que o derrotam.
- **Fim de partida:** ocorre por falta de cartas (`CARDS_DEPLETED`), empate na última carta (`TIE_ON_LAST_CARD`) ou limite configurável de `10` a `200` rodadas (`MAX_ROUNDS_REACHED`, padrão `50`).

Fontes científicas em [`docs/fontes.md`](docs/fontes.md) e créditos/licenças livres das imagens em [`docs/imagens.md`](docs/imagens.md) (31 fotos verificadas do Wikimedia Commons sob Domínio Público, CC0, CC BY ou CC BY-SA; `C8` *Bothrops pirajai* utiliza fallback visual do Grupo C por ausência de foto verificada com licença livre).

---

## Como rodar do zero (3 comandos)

> **Aviso de segurança:** as credenciais de exemplo em `.env.example` (como `POSTGRES_PASSWORD=troque_esta_senha_local`) são **apenas para uso local e desenvolvimento**. Nunca reutilize senhas padrão em ambientes compartilhados ou de produção.

Pré-requisitos: **Git** e **Docker Desktop** em execução.

```powershell
# 1. Clonar o repositório e entrar na pasta
git clone https://github.com/Abiguelini/super_trunfo.git && cd super_trunfo

# 2. Criar o arquivo .env local a partir do modelo
Copy-Item .env.example .env

# 3. Subir PostgreSQL 16 + API (:8080) + Front-end Vite (:5173)
docker compose --profile app up -d --build
```

*(No Windows PowerShell 5.1, caso prefira executar o comando 1 em duas linhas: `git clone https://github.com/Abiguelini/super_trunfo.git` seguido de `cd super_trunfo`.)*

### Outros perfis Docker Compose

```powershell
# Pilha completa em modo produção (PostgreSQL + API :8080 + Front build/Nginx :8081)
docker compose --profile prod up -d --build

# Perfis individuais (sem afetar os demais)
docker compose up -d                              # Apenas PostgreSQL 16 (:5432)
docker compose --profile api up -d --build        # PostgreSQL + API (:8080)
docker compose --profile front up -d --build      # Apenas Front dev (:5173)
```

URLs:
- **Front-end (dev Vite):** `http://localhost:5173`
- **Front-end (prod Nginx):** `http://localhost:8081`
- **Swagger UI (API):** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

### 3. Rodar o Front-end localmente (Node 20+)

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

### 4. Rodar todos os testes e build

```powershell
# Back-end: unitários + integração com PostgreSQL 16 real via Testcontainers
cd backend
.\mvnw.cmd test

# Front-end (localmente com Node 20+)
cd frontend
npm test
npm run build

# Front-end (dentro do container Docker, sem precisar instalar Node localmente)
docker compose --profile front exec -T front npm test
docker compose --profile front exec -T front npm run build
```

### 5. Encerrar os containers

```powershell
docker compose --profile app --profile prod down
```

---

## Endpoints da API REST

Todos os erros seguem RFC 7807 (`application/problem+json` — `ProblemDetail`): `400` (validação/atributo/enum inválido), `404` (recurso inexistente) e `409` (turno errado, partida encerrada ou conflito de concorrência `@Version`/`expectedRoundNumber`).

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/decks` | Lista os baralhos disponíveis com quantidade de cartas. |
| `GET` | `/api/decks/{id}` | Detalhes do baralho e seus 5 atributos ordenados. |
| `GET` | `/api/decks/{id}/cards` | Lista as 32 cartas do baralho ordenadas (`JOIN FETCH` em consulta única). |
| `GET` | `/api/cards/{id}` | Detalhes completos de uma carta com atributos e fontes. |
| `POST` | `/api/games` | Cria partida (`deckId`, `playerNickname` opcional, `maxRounds` 10–200, `difficulty` `EASY`/`NORMAL`). |
| `GET` | `/api/games/{id}` | Estado atual da partida (**nunca expõe a carta do computador**, apenas `cpuCardCount`). |
| `POST` | `/api/games/{id}/rounds` | Resolve a próxima rodada (`attributeId` na vez do jogador; omitido na vez do CPU; `expectedRoundNumber` opcional). |
| `GET` | `/api/games/{id}/history` | Histórico completo das rodadas e estatísticas da partida. |

### Exemplo rápido no PowerShell

```powershell
$game = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/games" `
  -ContentType "application/json; charset=utf-8" `
  -Body '{"deckId": 1, "playerNickname": "Alvaro", "maxRounds": 50, "difficulty": "NORMAL"}'

# Jogada do jogador (rodada 1)
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/games/$($game.gameId)/rounds" `
  -ContentType "application/json; charset=utf-8" `
  -Body '{"attributeId": 1, "expectedRoundNumber": 1}'

# Jogada do computador (omitir attributeId)
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/games/$($game.gameId)/rounds" `
  -ContentType "application/json; charset=utf-8" `
  -Body '{"expectedRoundNumber": 2}'
```

---

## Decisões técnicas

- **Nenhuma regra de jogo no front-end:** toda comparação, empate, Super Trunfo e decisão do CPU roda exclusivamente no `GameEngine` (Java puro, testável sem banco) dentro de uma única `@Transactional` por rodada no `GameService`.
- **Segurança contra vazamento da mão do CPU:** `GET /api/games/{id}` retorna apenas `playerTopCard` e `cpuCardCount`; a carta do CPU só é revelada no `RoundResponse` de uma rodada já resolvida.
- **Proteção contra duplo clique / concorrência:** combinação de `@Version` (otimistic locking com `saveAndFlush` antes de atualizar pilhas) e `expectedRoundNumber = roundCount + 1`, devolvendo `409 Conflict` e sincronizando automaticamente no front-end.
- **Precisão numérica:** `NUMERIC(16,4)` + `BigDecimal.compareTo` para suportar desde `0.0080 kg` (`C7`) até `125000.0000 kg` (`B8`) sem erro de ponto flutuante.
- **CPU sem distorção por outliers:** no modo `NORMAL`, o `RelativeBestCpuSelector` escolhe o atributo que vence mais cartas no baralho (evitando que os 125.000 kg da baleia-azul achatem pesos médios).
- **Licenciamento rigoroso:** todas as imagens possuem licença livre comprovada no Wikimedia Commons, com atribuição explícita na Galeria e na página `/credits`, mantendo fallback visual elegante quando não há foto livre verificada (`C8`).

---

## Limitações conhecidas do MVP

- **Sem autenticação/login:** jogadores são criados de forma anônima (apelido opcional, padrão `"Anônimo"`).
- **IDs sequenciais:** partidas usam `BIGSERIAL` (`1, 2, 3...`), portanto qualquer pessoa com o `id` acessa aquela partida. Autenticação e controle de acesso ficam para evoluções futuras (Fase 7).
- **Carta `C8` sem fotografia:** *Bothrops pirajai* não possui imagem com licença livre verificada no Wikimedia Commons e usa o fallback visual do Grupo C.

---

## Roteiro de demonstração (3 minutos)

1. **0:00 – 0:30 | Início e proposta educativa (`http://localhost:5173` ou `:8081`):**
   - Apresente o Eco Super Trunfo (dados oficiais da Portaria MMA nº 148/2022), informe um apelido, escolha a dificuldade (**Normal** ou **Fácil**) e o limite de rodadas (`10`–`200`), e clique em **Nova partida**.
2. **0:30 – 1:15 | Mesa de jogo e primeira rodada:**
   - Mostre o placar (`16 × 16`), a carta oculta do computador (sem vazamento no `GET`) e o selo **"menor vence"** em *Filhotes por ninhada/postura*.
   - Clique em um atributo: destaque a animação de virar a carta do computador, os valores formatados em pt-BR (`g` / `kg` / `t`, `cm` / `m`) e o bloco **"Você sabia?"** com link clicável para a fonte oficial.
3. **1:15 – 1:50 | Vez do computador e Super Trunfo / Empate:**
   - Quando o computador vencer, clique em **"Ver jogada do computador"** (`POST` sem `attributeId`) mostrando que a decisão vem da API. Se houver empate, destaque o monte acumulado e a ausência de vencedor; se aparecer `D1` (Ararinha-azul), explique a regra do Super Trunfo vs Grupo A.
4. **1:50 – 2:25 | Galeria e Créditos (`/gallery` e `/credits`):**
   - Abra a **Galeria**, filtre por grupo (A–D) e clique em uma carta para mostrar os 5 atributos com suas fontes e o bloco **Crédito da imagem** (autor, licença e link do Wikimedia Commons). Mostre rapidamente a página **Créditos** e o fallback honesto da `C8`.
5. **2:25 – 3:00 | API, Swagger e Qualidade (`http://localhost:8080/swagger-ui.html`):**
   - Abra o Swagger UI destacando `GET /api/decks`, `POST /api/games`, `POST /api/games/{id}/rounds` e `GET /api/games/{id}/history`, e mencione a suíte automatizada (Testcontainers PostgreSQL 16 real + testes de concorrência 409 + 250 partidas invariantes + Vitest no front).

---

## Prints das telas (`docs/screenshots/`)

> **Pendente de captura manual:** os arquivos de imagem abaixo ainda não foram adicionados ao repositório. Assim que forem salvos em `docs/screenshots/`, substitua os marcadores pelos links Markdown de imagem.

- `[PRINT PENDENTE]` `docs/screenshots/01-inicio.png` — **Início** (apelido opcional, limite de rodadas, seletor Fácil/Normal e "Continuar última partida")
- `[PRINT PENDENTE]` `docs/screenshots/02-mesa-jogo.png` — **Mesa de jogo** (carta do jogador com foto inteira em 4:3, selo "menor vence", placar e carta oculta do CPU)
- `[PRINT PENDENTE]` `docs/screenshots/03-resultado-rodada.png` — **Resultado da rodada** (carta do CPU revelada, valores comparados e bloco "Você sabia?" com link da fonte)
- `[PRINT PENDENTE]` `docs/screenshots/04-fim-partida.png` — **Fim de partida** (vencedor, motivo traduzido, estatísticas e histórico de rodadas)
- `[PRINT PENDENTE]` `docs/screenshots/05-galeria-detalhe.png` — **Galeria** (32 cartas com filtro por grupo e modal de detalhes + crédito da imagem)
- `[PRINT PENDENTE]` `docs/screenshots/06-creditos.png` — **Créditos** (`/credits` com autoria, licenças livres, indicação de redimensionamento e links do Wikimedia Commons)

---

## Roadmap das fases

- [x] **Fase 0 — Planejamento:** regras, estrutura do monorepo, `.env.example`, `docker-compose.yml` e `docs/architecture.md`.
- [x] **Fase 1 — Dados:** baralho de 32 espécies ameaçadas com fontes oficiais (`docs/fontes.md`), ER Mermaid e migrations Flyway `V1`–`V3`.
- [x] **Fase 2 — Back-end base:** Spring Boot 3, entidades JPA, catálogo somente leitura em 1 query `JOIN FETCH`, Swagger UI, `ProblemDetail` e Testcontainers.
- [x] **Fase 3 — Motor do jogo:** `GameEngine` puro, embaralhamento determinístico, empate, Super Trunfo configurável, `maxRounds`, seletores de CPU e invariantes de 250 partidas.
- [x] **Fase 4 — API de partida:** migration `V4`, endpoints de `games`/`rounds`/`history`, concorrência `@Version` (409), CORS preflight e testes Testcontainers.
- [x] **Fase 5 — Front-end:** React 19 + Vite + TypeScript + Tailwind v4, todas as telas do jogo, galeria, `parseSources`, formatação pt-BR e Vitest.
- [x] **Fase 6 — Polimento:** testes dos 3 motivos de fim no Postgres real, dificuldade `EASY`/`NORMAL` (`V5`), 31 fotos verificadas de licença livre do Wikimedia Commons (`V6` + `docs/imagens.md` + `/credits` + créditos na Galeria), UX/360 px/acessibilidade, Docker prod com Nginx + CORS e README final com roteiro de 3 minutos.
- [ ] **Fase 7 — Extras (futuro):** login, ranking, multiplayer 1x1, quiz bônus e deploy em nuvem.
