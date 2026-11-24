package com.estoque.usuario_service.mapper;

import com.estoque.usuario_service.dto.UserRequestDto;
import com.estoque.usuario_service.dto.UserResponseDto;
import com.estoque.usuario_service.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "active", ignore = true)
    User toEntity(UserRequestDto dto);

    UserResponseDto toResponse(User user);
}
