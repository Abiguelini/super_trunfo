-- ==============================================================================
-- V5__add_game_difficulty.sql
-- Adiciona o nível de dificuldade do computador na tabela games (sem alterar V1-V4):
-- - EASY: atributo escolhido aleatoriamente (RandomCpuSelector)
-- - NORMAL: atributo relativamente mais forte no baralho (RelativeBestCpuSelector)
-- ==============================================================================

ALTER TABLE games
    ADD COLUMN difficulty VARCHAR(10) NOT NULL DEFAULT 'NORMAL'
        CHECK (difficulty IN ('EASY', 'NORMAL'));
