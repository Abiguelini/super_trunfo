package com.ecosupertrunfo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;

public record PlayRoundRequest(
        @Schema(description = "ID do atributo escolhido pelo jogador. Omita (null) na vez do computador.", example = "1")
        Long attributeId,

        @Min(value = 1, message = "expectedRoundNumber deve ser maior ou igual a 1.")
        @Schema(description = "Número esperado da próxima rodada (opcional; protege contra duplo clique sequencial retornando 409)", example = "1")
        Integer expectedRoundNumber
) {
}
