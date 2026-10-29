package com.estoque.cadastro_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequestDto(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must have a maximum of 100 characters")
        String name,

        @NotBlank(message = "Description is required")
        @Size(max = 500, message = "Description must have a maximum of 500 characters")
        String description

) {
}
