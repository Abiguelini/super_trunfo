package com.ecosupertrunfo.domain;

/**
 * Nível de dificuldade do computador na escolha de atributos:
 * - EASY: escolha aleatória entre os 5 atributos (RandomCpuSelector).
 * - NORMAL: escolha do atributo relativamente mais forte no baralho (RelativeBestCpuSelector).
 */
public enum CpuDifficulty {
    EASY,
    NORMAL
}
