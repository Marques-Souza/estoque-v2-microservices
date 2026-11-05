package com.estoque.estoque_service.dto;

import com.estoque.estoque_service.enums.MovementType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record StockMovementResponseDto(
        UUID id,
        UUID productId,
        MovementType type,
        Integer quantity,
        UUID userId,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
        LocalDateTime createdAt
) {
}
