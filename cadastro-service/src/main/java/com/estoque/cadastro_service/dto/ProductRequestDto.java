package com.estoque.cadastro_service.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequestDto(

        @NotBlank(message = "Name is required")
        @Size(max = 150, message = "Name must have a maximum of 150 characters")
        String name,

        @NotBlank(message = "Code is required")
        @Size(max = 50, message = "Code must have a maximum of 50 characters")
        String code,

        @NotNull(message = "Unit price is required")
        @Positive(message = "Unit price must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "Unit price must have a maximum of 8 digits and 2 decimal places")
        BigDecimal unitPrice,

        @NotNull(message = "Category ID is required")
        UUID categoryId
) {
}
