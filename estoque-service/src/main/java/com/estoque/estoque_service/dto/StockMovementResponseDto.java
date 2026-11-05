package com.estoque.estoque_service.dto;

import com.estoque.estoque_service.enums.MovementType;

import java.time.LocalDateTime;
import java.util.UUID;

public record StockMovementResponseDto(
        UUID id,
        UUID productId,
        MovementType type,
        Integer quantity,
        UUID userId,
        LocalDateTime createdAt
) {
}
