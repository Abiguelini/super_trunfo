-- ==============================================================================
-- V4__add_game_control_columns.sql
-- Evolução da tabela games (sem alterar V1-V3) para suportar na Fase 4:
-- 1) max_rounds (10 a 200): persiste o limite de rodadas configurável da partida;
-- 2) round_count: contador de rodadas atualizado em toda jogada (força incremento de @Version);
-- 3) finish_reason: motivo exato do encerramento da partida;
-- 4) version: controle de concorrência otimista (@Version) contra duplo clique (409 Conflict).
-- ==============================================================================

ALTER TABLE games
    ADD COLUMN max_rounds INT NOT NULL DEFAULT 50
        CHECK (max_rounds BETWEEN 10 AND 200),
    ADD COLUMN round_count INT NOT NULL DEFAULT 0
        CHECK (round_count >= 0),
    ADD COLUMN finish_reason VARCHAR(30)
        CHECK (finish_reason IN ('CARDS_DEPLETED', 'TIE_ON_LAST_CARD', 'MAX_ROUNDS_REACHED')),
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
