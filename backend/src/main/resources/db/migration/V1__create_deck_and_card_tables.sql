-- ==============================================================================
-- V1__create_deck_and_card_tables.sql
-- Tabelas de catálogo do Eco Super Trunfo: baralhos, atributos, cartas e valores.
-- ==============================================================================

CREATE TABLE decks (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    -- Grupo que vence a carta Super Trunfo (padrão clássico configurável: 'A')
    super_trump_defeated_by_group CHAR(1) NOT NULL DEFAULT 'A'
        CHECK (super_trump_defeated_by_group IN ('A', 'B', 'C', 'D')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE attributes (
    id BIGSERIAL PRIMARY KEY,
    deck_id BIGINT NOT NULL REFERENCES decks(id) ON DELETE CASCADE,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    unit VARCHAR(50) NOT NULL,
    -- TRUE = maior valor vence; FALSE = menor valor vence
    higher_wins BOOLEAN NOT NULL DEFAULT TRUE,
    display_order SMALLINT NOT NULL CHECK (display_order BETWEEN 1 AND 5),
    CONSTRAINT uq_attributes_deck_code UNIQUE (deck_id, code),
    CONSTRAINT uq_attributes_deck_order UNIQUE (deck_id, display_order)
);

CREATE TABLE cards (
    id BIGSERIAL PRIMARY KEY,
    deck_id BIGINT NOT NULL REFERENCES decks(id) ON DELETE CASCADE,
    code VARCHAR(10) NOT NULL,
    -- Evitamos o nome "group" porque GROUP é palavra reservada em SQL
    card_group CHAR(1) NOT NULL CHECK (card_group IN ('A', 'B', 'C', 'D')),
    name VARCHAR(120) NOT NULL,
    scientific_name VARCHAR(150),
    category VARCHAR(80) NOT NULL,
    image_url VARCHAR(255),
    is_super_trump BOOLEAN NOT NULL DEFAULT FALSE,
    fun_fact TEXT NOT NULL,
    fun_fact_source VARCHAR(500) NOT NULL,
    CONSTRAINT uq_cards_deck_code UNIQUE (deck_id, code)
);

-- Índice único parcial do PostgreSQL: garante no nível do banco no máximo 1 Super Trunfo por baralho
CREATE UNIQUE INDEX uq_cards_one_super_trump_per_deck
    ON cards (deck_id)
    WHERE is_super_trump = TRUE;

CREATE TABLE card_attribute_values (
    id BIGSERIAL PRIMARY KEY,
    card_id BIGINT NOT NULL REFERENCES cards(id) ON DELETE CASCADE,
    attribute_id BIGINT NOT NULL REFERENCES attributes(id) ON DELETE CASCADE,
    -- NUMERIC(16,4) evita erro de ponto flutuante e preserva pesos em gramas (ex.: 0.0080 kg) e toneladas (125000.0000 kg)
    numeric_value NUMERIC(16, 4) NOT NULL,
    -- URL completa da fonte + faixa original (PM) e contexto (ex.: vida livre ou cativeiro)
    source VARCHAR(500) NOT NULL,
    CONSTRAINT uq_card_attribute_values_pair UNIQUE (card_id, attribute_id)
);
