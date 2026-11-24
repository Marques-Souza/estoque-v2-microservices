package com.estoque.usuario_service.dto;

import com.estoque.usuario_service.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRequestDto(

        @NotBlank(message = "Name is required")
        @Size(max = 150, message = "Name must have a maximum of 150 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Size(max = 150, message = "Email must have a maximum of 150 characters")
        @Email(message = "Email must be valid")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must have between 8 and 72 characters")
        String password,

        @NotNull(message = "Role is required")
        Role role
) {
}
