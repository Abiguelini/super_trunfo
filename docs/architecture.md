# Arquitetura e Regras de Negócio — Eco Super Trunfo

Este documento registra as decisões de arquitetura e as regras fechadas na **Fase 0** para guiar as próximas fases do projeto.

---

## 1. Princípios arquiteturais

1. **Toda regra do jogo fica no back-end:** o front-end não embaralha, não compara atributos e não conhece a carta do computador antes da rodada ser resolvida. Ele apenas exibe o estado retornado pela API e envia a ação do jogador.
2. **Erros padronizados (RFC 7807):** toda resposta de erro da API usará `ProblemDetail` nativo do Spring Boot 3 (`type`, `title`, `status`, `detail`, `instance`).
3. **Integridade de dados ambientais:** nenhum número ambiental será inventado. Toda carta e valor de atributo carregam a fonte oficial ou a marcação explícita `A VERIFICAR`.
4. **Simplicidade didática:** código direto, camadas claras (`controller` → `service` → `repository`), sem abstrações desnecessárias.
5. **Configuração externa:** credenciais e portas vêm exclusivamente de variáveis de ambiente (`.env`), nunca fixas no código.

---

## 2. Regras detalhadas do motor do jogo (MVP)

### 2.1 Preparação da partida
- Um baralho válido possui **32 cartas** (`A1`–`D8`), exatamente **1 carta Super Trunfo** (`D1`) e **5 atributos numéricos** com flag `higherWins`.
- Ao criar uma partida (`POST /api/games`), o baralho é embaralhado e dividido igualmente: **16 cartas** para o jogador (`PLAYER`) e **16 cartas** para o computador (`CPU`).
- A partida guarda um *snapshot* da regra `superTrumpDefeatedByGroup` do baralho (padrão `'A'`), permitindo configurá-la sem alterar partidas antigas.
- O turno inicial começa com `PLAYER`.

### 2.2 Fluxo de uma rodada (`POST /api/games/{id}/rounds`)
- **Quando `currentTurn == PLAYER`:** o corpo da requisição envia `attributeId` (obrigatório).
- **Quando `currentTurn == CPU`:** o front exibe o botão *"Ver jogada do Computador"* e envia a requisição **sem** `attributeId`. O back-end escolhe o atributo do CPU (estratégia aleatória inicialmente; depois "melhor atributo") e resolve apenas aquela rodada.
- Em ambos os casos, apenas **uma rodada por requisição** é resolvida, garantindo que o jogador visualize a revelação da carta adversária e o **"Você sabia?"** da carta vencedora.

### 2.3 Critério de vitória da rodada
1. **Regra do Super Trunfo (avaliada primeiro):**
   - Mesmo com a carta Super Trunfo (`D1`), quem está na vez escolhe um atributo normalmente.
   - Se uma das cartas em disputa for `isSuperTrump = true`:
     - Ela **perde** se a carta adversária pertencer ao grupo `superTrumpDefeatedByGroup` (padrão `'A'`, ou seja, `A1`–`A8`).
     - Caso contrário, a carta Super Trunfo **vence** automaticamente, independentemente dos valores do atributo escolhido.
2. **Comparação numérica (quando não há Super Trunfo em jogo):**
   - Se `attribute.higherWins == true`, vence o maior valor.
   - Se `attribute.higherWins == false`, vence o menor valor.
   - Se os valores forem iguais, ocorre **empate (`DRAW`)**.

### 2.4 Movimentação das cartas e empate
- **Vitória (`PLAYER_WIN` ou `CPU_WIN`):** o vencedor recebe no final da sua fila as duas cartas disputadas e todas as cartas acumuladas na pilha de empate (`TIE_PILE`). O vencedor passa a deter a vez (`currentTurn`) na próxima rodada.
- **Empate (`DRAW`):**
  - As duas cartas disputadas vão para `TIE_PILE`.
  - Quem estava na vez (`currentTurn`) **continua escolhendo** o atributo na rodada seguinte.
  - **Caso de borda (última carta):** se um jogador empatar com sua última carta (ficando com 0 cartas na mão para disputar o desempate), ele **perde a partida imediatamente**. (Se ambos ficarem sem cartas simultaneamente, considera-se vitória do detentor do turno ou empate técnico — será tratado explicitamente nos testes da Fase 3.)

### 2.5 Fim de partida
- A partida termina (`status = FINISHED`) assim que um dos lados fica com **0 cartas** na mão ao final de uma rodada.

---

## 3. Contrato da API REST

| Método | Endpoint | Responsabilidade |
|---|---|---|
| `GET` | `/api/decks` | Lista os baralhos disponíveis |
| `GET` | `/api/decks/{id}` | Detalhes do baralho + 5 atributos ordenados |
| `GET` | `/api/decks/{id}/cards` | Lista todas as cartas de um baralho ordenadas por código e atributos |
| `GET` | `/api/cards/{id}` | Retorna 1 carta com seus 5 atributos e fontes |
| `POST` | `/api/games` | Cria nova partida (`maxRounds` entre `10` e `200`, padrão `50`; `playerNickname` vazio assume `"Anônimo"`) |
| `GET` | `/api/games/{id}` | Retorna estado atual sem expor a mão do computador (somente `cpuCardCount` e `playerTopCard`) |
| `POST` | `/api/games/{id}/rounds` | Resolve a rodada atual (`attributeId` na vez do jogador; omitido na vez do CPU). Em empate (`DRAW`), `winnerFunFact` e `winnerFunFactSource` são `null`. |
| `GET` | `/api/games/{id}/history` | Lista o histórico ordenado de rodadas e estatísticas da partida |

### Erros padronizados (RFC 7807 — `application/problem+json`)
- **`404 Not Found`:** baralho, carta ou partida inexistente.
- **`400 Bad Request`:** `attributeId` fora do baralho, `attributeId` ausente na vez do jogador ou falha de validação (`maxRounds` fora de `10..200`, apelido > 60 chars).
- **`409 Conflict`:** turno errado, partida já `FINISHED` ou jogada duplicada/concorrente (`@Version` otimista em `games.version` e `expectedRoundNumber` opcional).

### Evolução de schema (Migration `V4`)
A migration `V4__add_game_control_columns.sql` adicionou em `games` (sem alterar `V1`–`V3`): `max_rounds` (`10..200`), `round_count`, `finish_reason` (`CARDS_DEPLETED`, `TIE_ON_LAST_CARD`, `MAX_ROUNDS_REACHED`) e `version` (`@Version`).

---

## 4. Modelo de Dados (aprovado na Fase 1)

O modelo relacional foi dividido em duas migrations de estrutura (`V1` catálogo e `V2` partidas) e uma migration de seed (`V3` baralho **Animais Ameaçados do Brasil**, 32 cartas e 160 valores documentados em [docs/fontes.md](fontes.md)).

### Decisões de modelagem
- **Precisão numérica (`NUMERIC(16, 4)`):** evita erros de arredondamento de ponto flutuante e comporta desde animais leves (`0,0080 kg` da lagartixa-da-areia) até grandes cetáceos (`125000,0000 kg` da baleia-azul).
- **Regra do Super Trunfo configurável (`super_trump_defeated_by_group`):** definida em `decks` (padrão `'A'`) e copiada como *snapshot* em `games` ao iniciar a partida.
- **Um único Super Trunfo por baralho:** garantido no PostgreSQL por índice único parcial (`WHERE is_super_trump = TRUE`).
- **Pilhas de cartas (`game_card_piles`):** cada carta da partida pertence a uma pilha (`PLAYER`, `CPU` ou `TIE_PILE`) ordenada por `position` crescente, preservando integridade referencial 100% relacional.
- **Rastreabilidade das fontes (`VARCHAR(500)`):** `card_attribute_values.source` armazena a URL completa de cada valor, a faixa original quando usado ponto médio (`PM`) e o tipo de registro de longevidade (vida livre ou cativeiro).

### Diagrama ER (Mermaid)

```mermaid
erDiagram
    DECKS ||--o{ ATTRIBUTES : "defines"
    DECKS ||--o{ CARDS : "contains"
    DECKS ||--o{ GAMES : "used_in"
    CARDS ||--o{ CARD_ATTRIBUTE_VALUES : "has"
    ATTRIBUTES ||--o{ CARD_ATTRIBUTE_VALUES : "measured_by"
    PLAYERS ||--o{ GAMES : "plays"
    GAMES ||--o{ GAME_CARD_PILES : "tracks_hands"
    CARDS ||--o{ GAME_CARD_PILES : "placed_in"
    GAMES ||--o{ GAME_ROUNDS : "records"
    CARDS ||--o{ GAME_ROUNDS : "player_card"
    CARDS ||--o{ GAME_ROUNDS : "cpu_card"
    ATTRIBUTES ||--o{ GAME_ROUNDS : "chosen_attribute"

    DECKS {
        bigint id PK
        varchar code UK
        varchar name
        text description
        char super_trump_defeated_by_group
        timestamptz created_at
    }

    ATTRIBUTES {
        bigint id PK
        bigint deck_id FK
        varchar code
        varchar name
        varchar unit
        boolean higher_wins
        smallint display_order
    }

    CARDS {
        bigint id PK
        bigint deck_id FK
        varchar code
        char card_group
        varchar name
        varchar scientific_name
        varchar category
        varchar image_url
        boolean is_super_trump
        text fun_fact
        varchar fun_fact_source
    }

    CARD_ATTRIBUTE_VALUES {
        bigint id PK
        bigint card_id FK
        bigint attribute_id FK
        numeric numeric_value
        varchar source
    }

    PLAYERS {
        bigint id PK
        varchar nickname
        timestamptz created_at
    }

    GAMES {
        bigint id PK
        bigint deck_id FK
        bigint player_id FK
        varchar status
        varchar current_turn
        varchar winner
        char super_trump_defeated_by_group
        timestamptz created_at
        timestamptz finished_at
    }

    GAME_CARD_PILES {
        bigint id PK
        bigint game_id FK
        bigint card_id FK
        varchar pile
        int position
    }

    GAME_ROUNDS {
        bigint id PK
        bigint game_id FK
        int round_number
        varchar turn_owner
        bigint player_card_id FK
        bigint cpu_card_id FK
        bigint chosen_attribute_id FK
        numeric player_value
        numeric cpu_value
        varchar result
        boolean decided_by_super_trump
        int tie_pile_size_after
        timestamptz created_at
    }
```
