package com.estoque.estoque_service.dto;

import com.estoque.estoque_service.enums.MovementType;

import java.time.LocalDateTime;

public record MovementReportRow(

        LocalDateTime createdAt,
        String productName,
        MovementType type,
        Integer quantity,
        String userName
) {
}
