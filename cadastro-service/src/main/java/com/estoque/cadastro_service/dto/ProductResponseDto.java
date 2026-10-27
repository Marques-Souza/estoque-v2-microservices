package com.estoque.cadastro_service.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponseDto(

        UUID id,
        String name,
        String code,
        BigDecimal unitPrice,
        String imageUrl

) {
}
