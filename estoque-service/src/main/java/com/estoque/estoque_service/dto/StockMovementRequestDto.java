package com.estoque.estoque_service.dto;

import com.estoque.estoque_service.enums.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record StockMovementRequestDto(

        @NotNull(message = "Product id is required")
        UUID productId,

        @NotNull(message = "User id is required")
        UUID userId,

        @NotNull(message = "Movement type is required")
        MovementType type,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater then zero")
        Integer quantity
) {
}
