package com.estoque.cadastro_service.mapper;

import com.estoque.cadastro_service.dto.SupplierRequestDto;
import com.estoque.cadastro_service.dto.SupplierRequestUpdateDto;
import com.estoque.cadastro_service.dto.SupplierResponseDto;
import com.estoque.cadastro_service.model.Supplier;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface SupplierMapper {

    @Mapping(target = "id", ignore = true)
    Supplier toEntity(SupplierRequestDto dto);

    SupplierResponseDto toResponse(Supplier supplier);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cnpj", ignore = true)
    void updateEntity(SupplierRequestUpdateDto dto, @MappingTarget Supplier supplier);
}
