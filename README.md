# Eco Super Trunfo

Jogo de cartas educativo no estilo **Super Trunfo** sobre a fauna brasileira ameaçada de extinção, baseado na **Portaria MMA nº 148/2022 (ICMBio)**.

O projeto combina partidas contra o computador (modos **Fácil** e **Normal**) com dados científicos verificáveis e curiosidades (*"Você sabia?"*) acompanhadas de suas fontes originais a cada rodada.

---

## Arquitetura

```mermaid
flowchart LR
    Browser["Navegador do Jogador<br/>(Desktop / Mobile 360px+)"]
    FrontDev["Front-end Dev<br/>React 19 + Vite + Tailwind<br/>(localhost:5173)"]
    FrontProd["Front-end Prod<br/>Build estático + Nginx<br/>(localhost:8081)"]
    API["Back-end API REST<br/>Java 21 + Spring Boot 3.4<br/>(localhost:8080)"]
    Engine["GameEngine (Java puro)<br/>+ CpuAttributeSelector<br/>(EASY / NORMAL)"]
    DB["PostgreSQL 16<br/>+ Flyway (V1 a V7)"]

    Browser -->|"HTTP (dev)"| FrontDev
    Browser -->|"HTTP (prod)"| FrontProd
    Browser -->|"REST JSON / ProblemDetail<br/>(VITE_API_URL)"| API
    API --> Engine
    API -->|"JPA / Hibernate<br/>(@Version + @Transactional)"| DB
```

### Estrutura do repositório

```text
super_trunfo/
├── .env.example          # Modelo de variáveis de ambiente (copiar para .env)
├── .gitignore            # Arquivos ignorados pelo Git
├── docker-compose.yml    # PostgreSQL 16 + profiles (api, front, app, prod)
├── README.md             # Documentação principal do projeto
├── docs/
│   ├── architecture.md   # Regras, modelo ER (Mermaid) e contrato REST
│   ├── fontes.md         # Tabela das 32 cartas com faixas e URLs oficiais
│   ├── imagens.md        # Créditos, licenças livres e origens no Wikimedia Commons
│   └── screenshots/      # Prints das telas da aplicação
├── backend/              # API Java 21 + Spring Boot 3 + Flyway (V1–V7) + Testcontainers
└── frontend/             # React 19 + Vite + TypeScript + Tailwind v4 + Vitest + Nginx prod
```

---

## Baralho e regras do jogo

Baralho **Animais Ameaçados do Brasil** — 32 espécies listadas na **Portaria MMA nº 148/2022**:
- **Grupo A — Mamíferos Terrestres (`A1`–`A8`)** *(vencem o Super Trunfo `D1`)*
- **Grupo B — Fauna Aquática e Marinha (`B1`–`B8`)**
- **Grupo C — Répteis e Peixes (`C1`–`C8`)**
- **Grupo D — Aves (`D1`–`D8`)**, sendo `D1` (**Ararinha-azul**) o **Super Trunfo**

### Atributos das cartas
1. **Peso médio (`average_weight_kg`, `kg`)** — Maior vence (`higher_wins = true`). Exibido em `g`, `kg` ou `t` conforme a magnitude (`0,008 kg` → `8 g`; `125000 kg` → `125 t`).
2. **Comprimento médio (`average_length_cm`, `cm`)** — Maior vence (`higher_wins = true`). A partir de `100 cm`, exibido em metros (`135 cm` → `1,35 m`).
3. **Longevidade documentada (`lifespan_years`, `anos`)** — Maior vence (`higher_wins = true`), indicando média em vida livre ou máximo documentado na fonte de cada valor.
4. **Filhotes por ninhada/postura (`offspring_per_litter`, `filhotes/ovos`)** — **Menor vence** (`higher_wins = false`): espécies com menos filhotes por ciclo têm recuperação populacional mais lenta.
5. **Nível de ameaça (`threat_level`, escala `1–4` MMA 148/2022)** — Maior vence (`higher_wins = true`): `1 = VU`, `2 = EN`, `3 = CR`, `4 = EW`.

### Regras da partida
- As 32 cartas são embaralhadas e divididas igualmente (`16` para o jogador e `16` para o computador).
- **Dificuldade do computador:** `NORMAL` (padrão — `RelativeBestCpuSelector`, escolhe o atributo que vence mais cartas do baralho) ou `EASY` (`RandomCpuSelector`, escolha aleatória).
- **Empate:** as duas cartas acumulam no monte de empate e quem estava na vez continua escolhendo. Quem empatar sem cartas restantes perde (`TIE_ON_LAST_CARD`).
- **Super Trunfo (`D1`):** vence qualquer carta, exceto as do Grupo `A`, que o derrotam.
- **Fim de partida:** ocorre quando um lado fica sem cartas (`CARDS_DEPLETED`), empata na última carta (`TIE_ON_LAST_CARD`) ou atinge o limite configurável de `10` a `200` rodadas (`MAX_ROUNDS_REACHED`, padrão `50`).

---

## Como jogar

1. Na tela inicial, informe um apelido (opcional), escolha a dificuldade (**Normal** ou **Fácil**) e o limite de rodadas (`10` a `200`) e clique em **Nova partida**.
2. Na sua vez, clique em um dos 5 atributos da sua carta do topo (em *Filhotes por ninhada/postura*, o menor valor vence).
3. Confira o resultado da rodada com a carta revelada do computador e leia o bloco **"Você sabia?"** com a fonte citada.
4. Quando for a vez do computador, clique em **"Ver jogada do computador"** para resolver a rodada e continue até o encerramento da partida.

---

## Como rodar do zero

> **Aviso de segurança:** as credenciais de exemplo em `.env.example` (como `POSTGRES_PASSWORD=troque_esta_senha_local`) são **apenas para uso local e desenvolvimento**. Não reutilize senhas padrão em ambientes compartilhados ou de produção.

Pré-requisitos: **Git** e **Docker Desktop** em execução.

```powershell
# 1. Clonar o repositório e entrar na pasta
git clone https://github.com/Abiguelini/super_trunfo.git
cd super_trunfo

# 2. Criar o arquivo .env local a partir do modelo
Copy-Item .env.example .env

# 3. Subir PostgreSQL 16 + API (:8080) + Front-end Vite (:5173)
docker compose --profile app up -d --build
```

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

### Rodar o Front-end localmente (Node 20+)

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

### Rodar testes e build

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

### Encerrar os containers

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
| `GET` | `/api/games/{id}` | Estado atual da partida (**não expõe a carta do computador**, apenas `cpuCardCount`). |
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

- **Regras centralizadas no back-end:** comparação de atributos, empate, Super Trunfo e decisão do computador rodam no `GameEngine` (Java puro, testável sem banco), orquestrado em uma única `@Transactional` por rodada no `GameService`.
- **Proteção da mão do computador:** `GET /api/games/{id}` retorna apenas `playerTopCard` e `cpuCardCount`; a carta do computador só é retornada no `RoundResponse` após a resolução da rodada.
- **Proteção contra duplo clique e concorrência:** combinação de `@Version` (optimistic locking com `saveAndFlush` antes de atualizar pilhas) e `expectedRoundNumber = roundCount + 1`, devolvendo `409 Conflict` e recarregando o estado no front-end.
- **Precisão numérica:** `NUMERIC(16,4)` e `BigDecimal.compareTo` para representar desde `0.0080 kg` (`C7`) até `125000.0000 kg` (`B8`) sem erro de ponto flutuante.
- **Seleção de atributos sem distorção por extremos:** no modo `NORMAL`, o `RelativeBestCpuSelector` escolhe o atributo que vence mais cartas no baralho, evitando que valores extremos (como `125.000 kg` da baleia-azul) distorçam a comparação.
- **Imagens e licenças:** 31 cartas utilizam fotografias com licenças livres do Wikimedia Commons (redimensionadas), com atribuição na Galeria e na página `/credits`. A carta `C8` (*Bothrops pirajai*) utiliza uma ilustração gerada por IA (Gemini / Google, uso educacional, ilustrativa da espécie, não é uma fotografia) por ausência de foto livre da espécie.

---

## Limitações conhecidas

- **Sem autenticação/login:** jogadores são criados de forma anônima (apelido opcional, padrão `"Anônimo"`).
- **IDs sequenciais:** partidas usam `BIGSERIAL` (`1, 2, 3...`), portanto qualquer pessoa com o `id` acessa aquela partida. Autenticação e controle de acesso ficam para evoluções futuras.
- **Carta `C8` com ilustração gerada por IA:** *Bothrops pirajai* não possui fotografia sob licença livre verificada no Wikimedia Commons nem no iNaturalist; por isso, utiliza uma ilustração própria gerada por IA (Gemini / Google, ilustrativa da espécie, não é uma fotografia), enquanto as outras 31 cartas utilizam fotografias do Wikimedia Commons.

---

## Prints das telas

### Início
![Tela inicial — apelido opcional, limite de rodadas, seletor Fácil/Normal e Continuar última partida](docs/screenshots/01-inicio.png)

### Mesa de jogo
![Mesa de jogo — carta do jogador em 4:3, selo menor vence, placar e carta oculta do computador](docs/screenshots/02-mesa.png)

### Resultado da rodada
![Resultado da rodada — carta do computador revelada, valores comparados e bloco Você sabia? com fonte](docs/screenshots/03-resultado.png)

### Fim de partida
![Fim de partida — vencedor, motivo traduzido, estatísticas e histórico de rodadas](docs/screenshots/04-fim.png)

### Galeria
![Galeria — 32 cartas com filtro por grupo e modal de detalhes com crédito da imagem](docs/screenshots/05-galeria.png)

### Créditos
![Créditos — autoria, licenças livres, indicação de redimensionamento e links do Wikimedia Commons](docs/screenshots/06-creditos.png)

---

## Créditos e documentação adicional

- **Fontes científicas das 32 cartas:** [`docs/fontes.md`](docs/fontes.md)
- **Créditos, licenças livres e origens das imagens:** [`docs/imagens.md`](docs/imagens.md) (também acessível na aplicação em `/credits`)
- **Arquitetura, modelo ER e contrato da API:** [`docs/architecture.md`](docs/architecture.md)

---

## Versões

- **`v1.0.0`** — Versão inicial completa (baralho de 32 espécies com migrations `V1`–`V6`, API Spring Boot 3, motor de jogo, front-end React/Tailwind, modo Fácil/Normal, imagens livres com créditos e Docker dev/Nginx).
- **`v1.0.1`** — Correção de carregamento de imagens em cache na transição entre a mesa de jogo e o painel de resultado, com testes de regressão.
- **`v1.0.2`** — Limpeza mínima de código e arquivos não usados (`refactor/cleanup`), mantendo o comportamento inalterado.
- **`v1.0.3`** — Adição da ilustração gerada por IA (Gemini / Google, 800×600 px) para a carta `C8` (*Bothrops pirajai*) via migration `V7`, com atribuição explícita na Galeria, em `/credits` e na documentação.
