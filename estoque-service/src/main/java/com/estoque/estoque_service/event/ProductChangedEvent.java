package com.estoque.estoque_service.event;

import java.util.UUID;

public record ProductChangedEvent(
        UUID productId,
        String name,
        boolean active
) {
}
