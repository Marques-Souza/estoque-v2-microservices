package com.estoque.estoque_service.controller;

import com.estoque.estoque_service.dto.MinimumStockRequestDto;
import com.estoque.estoque_service.dto.StockMovementRequestDto;
import com.estoque.estoque_service.dto.StockMovementResponseDto;
import com.estoque.estoque_service.dto.StockResponseDto;
import com.estoque.estoque_service.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @PostMapping("movements")
    public ResponseEntity<StockMovementResponseDto> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody StockMovementRequestDto dto){
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(stockService.create(dto, userId));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<StockResponseDto> findByProductId(
            @PathVariable UUID productId){
        StockResponseDto response = stockService.findByProductId(productId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{productId}/movements")
    public ResponseEntity<Page<StockMovementResponseDto>> findAll(
            @PathVariable UUID productId,
            @PageableDefault(page = 0, size = 10, sort = "createdAt",
            direction = Sort.Direction.DESC)Pageable pageable){
        Page<StockMovementResponseDto> response = stockService.findAll(productId, pageable);
        return  ResponseEntity.ok(response);

    }

    @PatchMapping("/{productId}/minimum-stock")
    public ResponseEntity<StockResponseDto> updateMinimum(
            @PathVariable UUID productId,
            @Valid @RequestBody MinimumStockRequestDto dto){
        StockResponseDto response = stockService.updateMinimumStock(productId, dto);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/low-stock")
    public ResponseEntity<Page<StockResponseDto>> findLowStock(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "quantity",
                    direction = Sort.Direction.ASC) Pageable pageable){

        Page<StockResponseDto> response = stockService.findLowStock(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<StockResponseDto>> findAll(
            @PageableDefault(page = 0, size = 10) Pageable pageable){
        Page<StockResponseDto> response = stockService.findAll(pageable);
        return ResponseEntity.ok(response);
    }

}
