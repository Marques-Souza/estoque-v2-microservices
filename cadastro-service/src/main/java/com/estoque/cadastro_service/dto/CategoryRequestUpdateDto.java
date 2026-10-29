package com.estoque.cadastro_service.dto;

import jakarta.validation.constraints.Size;

public record CategoryRequestUpdateDto(

        @Size(max = 100, message = "Name must have a maximum of 100 characters")
        String name,

        @Size(max = 500, message = "Description must have a maximum of 500 characters")
        String description
) {
}
