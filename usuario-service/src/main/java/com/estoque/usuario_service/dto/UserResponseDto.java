package com.estoque.usuario_service.dto;

import com.estoque.usuario_service.enums.Role;

import java.util.UUID;

public record UserResponseDto(

        UUID id,
        String name,
        String email,
        Role role,
        boolean active
) {
}
