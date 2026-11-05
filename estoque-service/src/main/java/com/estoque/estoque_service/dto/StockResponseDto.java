package com.estoque.estoque_service.dto;

import java.util.UUID;

public record StockResponseDto(
        UUID id,
        UUID productId,
        Integer quantity,
        Integer minimumStock
) {
}
