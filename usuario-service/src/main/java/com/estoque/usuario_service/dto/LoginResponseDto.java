package com.estoque.usuario_service.dto;

public record LoginResponseDto(

        String accessToken,
        String tokenType
) {
}
