package com.estoque.estoque_service.controller;

import com.estoque.estoque_service.dto.StockMovementRequestDto;
import com.estoque.estoque_service.dto.StockMovementResponseDto;
import com.estoque.estoque_service.dto.StockResponseDto;
import com.estoque.estoque_service.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @PostMapping("movements")
    public ResponseEntity<StockMovementResponseDto> create(
            @Valid @RequestBody StockMovementRequestDto dto){
        StockMovementResponseDto response = stockService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<StockResponseDto> findByProductId(
            @PathVariable UUID productId){
        StockResponseDto response = stockService.findByProductId(productId);
        return ResponseEntity.ok(response);
    }

}
