package com.estoque.estoque_service.mapper;

import com.estoque.estoque_service.dto.StockMovementResponseDto;
import com.estoque.estoque_service.dto.StockResponseDto;
import com.estoque.estoque_service.model.Stock;
import com.estoque.estoque_service.model.StockMovement;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StockMapper {

    StockResponseDto toResponse(Stock stock);

    StockMovementResponseDto toResponse(StockMovement stockMovement);
}
