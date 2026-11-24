-- ==============================================================================
-- V2__create_game_and_player_tables.sql
-- Tabelas operacionais de partida: jogadores, partidas, pilhas de cartas e rodadas.
-- ==============================================================================

CREATE TABLE players (
    id BIGSERIAL PRIMARY KEY,
    nickname VARCHAR(60) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE games (
    id BIGSERIAL PRIMARY KEY,
    deck_id BIGINT NOT NULL REFERENCES decks(id),
    player_id BIGINT NOT NULL REFERENCES players(id),
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS'
        CHECK (status IN ('IN_PROGRESS', 'FINISHED', 'ABANDONED')),
    current_turn VARCHAR(10) NOT NULL DEFAULT 'PLAYER'
        CHECK (current_turn IN ('PLAYER', 'CPU')),
    winner VARCHAR(10)
        CHECK (winner IN ('PLAYER', 'CPU')),
    -- Snapshot da regra do baralho ao iniciar a partida, preservando o histórico caso o baralho mude depois
    super_trump_defeated_by_group CHAR(1) NOT NULL DEFAULT 'A'
        CHECK (super_trump_defeated_by_group IN ('A', 'B', 'C', 'D')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    finished_at TIMESTAMPTZ
);

CREATE TABLE game_card_piles (
    id BIGSERIAL PRIMARY KEY,
    game_id BIGINT NOT NULL REFERENCES games(id) ON DELETE CASCADE,
    card_id BIGINT NOT NULL REFERENCES cards(id),
    -- PLAYER = mão do jogador; CPU = mão do computador; TIE_PILE = monte acumulado de empates
    pile VARCHAR(15) NOT NULL CHECK (pile IN ('PLAYER', 'CPU', 'TIE_PILE')),
    -- Menor position = topo da pilha; cartas ganhas entram no final com MAX(position) + 1
    position INT NOT NULL,
    CONSTRAINT uq_game_card_piles_card UNIQUE (game_id, card_id)
);

CREATE INDEX idx_game_card_piles_lookup
    ON game_card_piles (game_id, pile, position);

CREATE TABLE game_rounds (
    id BIGSERIAL PRIMARY KEY,
    game_id BIGINT NOT NULL REFERENCES games(id) ON DELETE CASCADE,
    round_number INT NOT NULL,
    turn_owner VARCHAR(10) NOT NULL CHECK (turn_owner IN ('PLAYER', 'CPU')),
    player_card_id BIGINT NOT NULL REFERENCES cards(id),
    cpu_card_id BIGINT NOT NULL REFERENCES cards(id),
    chosen_attribute_id BIGINT NOT NULL REFERENCES attributes(id),
    -- Mesma precisão NUMERIC(16,4) de card_attribute_values para registrar o valor exato disputado
    player_value NUMERIC(16, 4) NOT NULL,
    cpu_value NUMERIC(16, 4) NOT NULL,
    result VARCHAR(15) NOT NULL CHECK (result IN ('PLAYER_WIN', 'CPU_WIN', 'DRAW')),
    decided_by_super_trump BOOLEAN NOT NULL DEFAULT FALSE,
    tie_pile_size_after INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_game_rounds_number UNIQUE (game_id, round_number)
);
