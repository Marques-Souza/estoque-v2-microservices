package com.estoque.estoque_service.mapper;

import com.estoque.estoque_service.dto.StockMovementRequestDto;
import com.estoque.estoque_service.dto.StockMovementResponseDto;
import com.estoque.estoque_service.dto.StockResponseDto;
import com.estoque.estoque_service.model.Stock;
import com.estoque.estoque_service.model.StockMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StockMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "userId", ignore = true)
    StockMovement toEntity(StockMovementRequestDto dto);

    StockResponseDto toResponse(Stock stock);

    StockMovementResponseDto toResponse(StockMovement stockMovement);
}
