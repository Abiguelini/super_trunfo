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

## 3. Contrato inicial da API REST

| Método | Endpoint | Responsabilidade |
|---|---|---|
| `GET` | `/api/decks` | Lista os baralhos disponíveis |
| `GET` | `/api/decks/{id}/cards` | Lista todas as cartas de um baralho (usado na Galeria) |
| `POST` | `/api/games` | Cria nova partida, embaralha e distribui as 32 cartas |
| `GET` | `/api/games/{id}` | Retorna estado atual da partida (placar, carta do topo do jogador, turno) |
| `POST` | `/api/games/{id}/rounds` | Resolve a rodada atual (`attributeId` na vez do jogador; vazio na vez do CPU) |
| `GET` | `/api/games/{id}/history` | Lista o histórico de rodadas da partida e estatísticas |

---

## 4. Próximo passo (Fase 1)
Na **Fase 1**, serão adicionados a este documento (e convertidos em migrations Flyway):
- O tema escolhido entre as 3 opções propostas;
- A tabela verificada das 32 cartas com fontes oficiais;
- O diagrama ER final em Mermaid.
