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

## Como rodar e validar localmente (até a Fase 1)

1. Crie o arquivo `.env` a partir do modelo:

```powershell
Copy-Item .env.example .env
```

2. Suba o banco de dados PostgreSQL 16 com Docker Compose:

```powershell
docker compose up -d --wait
docker compose ps
```

3. Aplique e valide as migrations da **Fase 1** (`V1`, `V2` e `V3`) no PostgreSQL 16:

```powershell
Get-Content backend/src/main/resources/db/migration/V1__create_deck_and_card_tables.sql -Raw | docker compose exec -T postgres psql -U supertrunfo_user -d supertrunfo -v ON_ERROR_STOP=1
Get-Content backend/src/main/resources/db/migration/V2__create_game_and_player_tables.sql -Raw | docker compose exec -T postgres psql -U supertrunfo_user -d supertrunfo -v ON_ERROR_STOP=1
Get-Content backend/src/main/resources/db/migration/V3__seed_brazil_endangered_fauna.sql -Raw | docker compose exec -T postgres psql -U supertrunfo_user -d supertrunfo -v ON_ERROR_STOP=1
```

4. Conferência rápida dos dados carregados:

```powershell
docker compose exec -T postgres psql -U supertrunfo_user -d supertrunfo -c "SELECT (SELECT COUNT(*) FROM cards) AS cards, (SELECT COUNT(*) FROM attributes) AS attributes, (SELECT COUNT(*) FROM card_attribute_values) AS values;"
```

5. Para encerrar o ambiente local (ou resetar o banco antes da Fase 2 com Flyway):

```powershell
# Apenas parar
docker compose down

# Parar e limpar volume do banco (útil antes do Flyway rodar do zero na Fase 2)
docker compose down -v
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

---

## Roadmap das fases

- [x] **Fase 0 — Planejamento:** regras, estrutura de pastas, `.env.example`, `README.md`, `docs/architecture.md` e `docker-compose.yml`.
- [x] **Fase 1 — Dados:** escolha do tema, lista das 32 cartas com fontes reais, modelo ER final, migrations Flyway (`V1`–`V3`) e validação no PostgreSQL 16.
- [ ] **Fase 2 — Back-end base:** projeto Spring Boot 3, entidades JPA, repositórios, endpoints de leitura, Swagger UI e testes.
- [ ] **Fase 3 — Motor do jogo:** embaralhamento, distribuição, resolução de rodadas, empate, Super Trunfo e fim de jogo com testes unitários.
- [ ] **Fase 4 — API de partida:** endpoints de `games` e `rounds`, estratégia do computador e erros em RFC 7807 (`ProblemDetail`).
- [ ] **Fase 5 — Front-end:** 5 telas responsivas (*mobile-first*) com identidade ecológica consumindo a API.
- [ ] **Fase 6 — Polimento:** animações, tratamento de erros, acessibilidade, prints no README e roteiro de demonstração.
- [ ] **Fase 7 — Extras (se houver tempo):** login, ranking, multiplayer 1x1, quiz bônus e deploy.
