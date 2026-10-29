package com.estoque.cadastro_service.dto.summary;

import java.util.UUID;

public record CategorySummaryDto(

        UUID id,
        String name
) {
}
