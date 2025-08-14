package com.bus.demo.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * Data Transfer Object for Money representation in the presentation layer.
 * This DTO prevents direct coupling between the presentation layer and domain objects.
 */
public record MoneyDTO(
        @Schema(description = "Amount value", example = "100.50", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal amount,

        @Schema(description = "Currency code", example = "EUR", requiredMode = Schema.RequiredMode.REQUIRED)
        String currency
) {
}