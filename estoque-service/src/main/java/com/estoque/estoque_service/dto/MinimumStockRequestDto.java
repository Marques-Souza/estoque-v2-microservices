package com.estoque.estoque_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record MinimumStockRequestDto(

        @NotNull(message = "Minimum stock is required")
        @PositiveOrZero(message = "Minimum stock cannot be negative")
        Integer minimumStock
) {
}
