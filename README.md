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

## Como rodar localmente (Fase 0)

1. Crie o arquivo `.env` a partir do modelo:

```powershell
Copy-Item .env.example .env
```

2. (Opcional) Edite o `.env` para ajustar a senha local do PostgreSQL.
3. Suba o banco de dados PostgreSQL com Docker Compose:

```powershell
docker compose up -d
```

4. Verifique se o contêiner está saudável (`healthy`):

```powershell
docker compose ps
```

5. Para encerrar o ambiente local:

```powershell
docker compose down
```

> **Nota:** na Fase 0, apenas o `postgres` sobe por padrão. Os serviços `api` e `front` serão ativados via `--profile` assim que os respectivos projetos forem criados nas Fases 2 e 5.

---

## Definição de pronto (por fase)

Uma fase só é considerada concluída quando atender a todos os critérios abaixo:
- Compila sem erros;
- Todos os testes passam;
- Roda corretamente via `docker compose up`;
- `README.md` atualizado com o que foi feito e como testar.

---

## O que foi feito na Fase 0

- Criada a estrutura inicial do monorepo (`/backend`, `/frontend`, `/docs`);
- Configurados `.env.example` e `.gitignore` (garantindo que nenhuma senha/chave fique no código ou no Git);
- Configurado `docker-compose.yml` com PostgreSQL 16 (`healthcheck`) ativo por padrão e `api`/`front` prontos sob `profiles`;
- Documentadas as regras fechadas da partida e o contrato inicial da API em `docs/architecture.md`;
- Inicializado o repositório Git com commits no padrão Conventional Commits.

---

## Roadmap das fases

- [x] **Fase 0 — Planejamento:** regras, estrutura de pastas, `.env.example`, `README.md`, `docs/architecture.md` e `docker-compose.yml`.
- [ ] **Fase 1 — Dados:** escolha do tema, lista das 32 cartas com fontes reais, modelo ER final, migrations Flyway e seed.
- [ ] **Fase 2 — Back-end base:** projeto Spring Boot 3, entidades JPA, repositórios, endpoints de leitura, Swagger UI e testes.
- [ ] **Fase 3 — Motor do jogo:** embaralhamento, distribuição, resolução de rodadas, empate, Super Trunfo e fim de jogo com testes unitários.
- [ ] **Fase 4 — API de partida:** endpoints de `games` e `rounds`, estratégia do computador e erros em RFC 7807 (`ProblemDetail`).
- [ ] **Fase 5 — Front-end:** 5 telas responsivas (*mobile-first*) com identidade ecológica consumindo a API.
- [ ] **Fase 6 — Polimento:** animações, tratamento de erros, acessibilidade, prints no README e roteiro de demonstração.
- [ ] **Fase 7 — Extras (se houver tempo):** login, ranking, multiplayer 1x1, quiz bônus e deploy.
