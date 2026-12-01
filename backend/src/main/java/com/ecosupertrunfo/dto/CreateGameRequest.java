package com.ecosupertrunfo.dto;

import com.ecosupertrunfo.domain.CpuDifficulty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateGameRequest(
        @NotNull(message = "deckId é obrigatório.")
        @Schema(description = "ID do baralho escolhido", example = "1")
        Long deckId,

        @Size(max = 60, message = "O apelido deve ter no máximo 60 caracteres.")
        @Schema(description = "Apelido opcional do jogador (vazio ou ausente assume 'Anônimo')", example = "Alvaro")
        String playerNickname,

        @Min(value = 10, message = "maxRounds deve ser no mínimo 10.")
        @Max(value = 200, message = "maxRounds deve ser no máximo 200.")
        @Schema(description = "Limite máximo de rodadas (10 a 200; padrão 50)", example = "50")
        Integer maxRounds,

        @Schema(description = "Dificuldade do computador: EASY (aleatório) ou NORMAL (melhor atributo relativo; padrão NORMAL)", example = "NORMAL")
        CpuDifficulty difficulty
) {
}
