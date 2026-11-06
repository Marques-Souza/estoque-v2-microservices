package com.estoque.cadastro_service.event;

import java.util.UUID;

public record ProductChangedEvent(
        UUID productId,
        String name,
        boolean active
) {
}
