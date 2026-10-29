package com.estoque.cadastro_service.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequestUpdateDto(

        @Size(max = 150, message = "Name must have a maximum of 150 characters")
        String name,

        @Size(max = 50, message = "Code must have a maximum of 50 characters")
        String code,

        @Positive(message = "Unit price must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "Unit price must have a maximum of 8 digits and 2 decimal places")
        BigDecimal unitPrice,


        UUID categoryId
) {
}
