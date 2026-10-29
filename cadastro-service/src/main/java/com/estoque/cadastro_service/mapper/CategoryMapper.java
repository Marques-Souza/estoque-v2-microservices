package com.estoque.cadastro_service.mapper;

import com.estoque.cadastro_service.dto.CategoryRequestDto;
import com.estoque.cadastro_service.dto.CategoryRequestUpdateDto;
import com.estoque.cadastro_service.dto.CategoryResponseDto;
import com.estoque.cadastro_service.model.Category;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "imagePublicId", ignore = true)
    @Mapping(target = "active", ignore = true)
    Category toEntity(CategoryRequestDto dto);

    CategoryResponseDto toResponse(Category category);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "imagePublicId", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(CategoryRequestUpdateDto dto, @MappingTarget Category category);
}
