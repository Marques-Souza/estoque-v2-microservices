package com.estoque.cadastro_service.dto;

import com.estoque.cadastro_service.model.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record SupplierRequestDto(
        @NotBlank(message = "Name is required")
        @Size(max = 150, message = "Name must be less than 150 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Size(max = 150, message = "Email must be less than 150 characters")
        @Pattern(regexp = "^\\S+@\\S+\\.\\S+$", message = "Email must be valid")
        String email,

        @NotBlank(message = "Phone is required")
        @Size(max = 20, message = "Phone must have a maximum of 20 characters")
        String phone,

        @NotBlank(message = "CNPJ is required")
        @Size(max = 14, message = "CNPJ must have a maximum of 14 characters")
        @Pattern(regexp = "^\\d{14}$", message = "CNPJ must have exactly 14 digits")
        String cnpj
) {
}
