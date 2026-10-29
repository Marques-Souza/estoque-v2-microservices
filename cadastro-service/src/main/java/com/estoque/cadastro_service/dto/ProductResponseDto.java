package com.estoque.cadastro_service.dto;

import com.estoque.cadastro_service.dto.summary.CategorySummaryDto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponseDto(

        UUID id,
        String name,
        String code,
        BigDecimal unitPrice,
        boolean active,
        CategorySummaryDto category,
        String imageUrl

) {
}
