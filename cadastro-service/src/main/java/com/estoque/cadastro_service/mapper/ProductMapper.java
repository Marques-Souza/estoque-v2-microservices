package com.estoque.cadastro_service.mapper;

import com.estoque.cadastro_service.dto.ProductRequestDto;
import com.estoque.cadastro_service.dto.ProductRequestUpdateDto;
import com.estoque.cadastro_service.dto.ProductResponseDto;
import com.estoque.cadastro_service.dto.summary.CategorySummaryDto;
import com.estoque.cadastro_service.model.Category;
import com.estoque.cadastro_service.model.Product;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "imagePublicId", ignore = true)
    Product toEntity(ProductRequestDto dto);

    CategorySummaryDto toCategorySummary(Category category);
    ProductResponseDto toResponse(Product product);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "imagePublicId", ignore = true)
    @Mapping(target = "category", ignore = true)
    void updateEntity(ProductRequestUpdateDto dto, @MappingTarget Product product);

}
