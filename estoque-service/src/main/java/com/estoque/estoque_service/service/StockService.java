package com.estoque.estoque_service.service;

import com.estoque.estoque_service.dto.*;
import com.estoque.estoque_service.enums.MovementType;
import com.estoque.estoque_service.exception.InsufficientStockException;
import com.estoque.estoque_service.exception.InvalidStockMovementException;
import com.estoque.estoque_service.exception.ProductNotFoundException;
import com.estoque.estoque_service.exception.StockNotFoundException;
import com.estoque.estoque_service.mapper.StockMapper;
import com.estoque.estoque_service.model.Product;
import com.estoque.estoque_service.model.Stock;
import com.estoque.estoque_service.model.StockMovement;
import com.estoque.estoque_service.report.MovementPdfGenerator;
import com.estoque.estoque_service.repository.ProductRepository;
import com.estoque.estoque_service.repository.StockMovementRepository;
import com.estoque.estoque_service.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;
    private final StockMapper stockMapper;
    private final ProductRepository productRepository;
    private final MovementPdfGenerator movementPdfGenerator;
    private static final int MAX_REPORT_ROWS = 5000;

    @Transactional
    public StockMovementResponseDto create(
            StockMovementRequestDto dto, UUID userId) {
        if (dto.type() == null) {
            throw new InvalidStockMovementException("Movement type is required");
        }

        Product product = productRepository.findById(dto.productId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found."));
        if (!product.isActive()) {
            throw new InvalidStockMovementException("Product is inactive.");
        }
        Stock stock = stockRepository.findByProductId(dto.productId())
                .orElse(null);

        if (stock == null) {
            if (dto.type() == MovementType.EXIT) {
                throw new InsufficientStockException("Cannot create an exit movement for a product with no stock");
            }
            stock = new Stock();
            stock.setProductId(dto.productId());
        }

        if (dto.type() == MovementType.ENTRY) {
            stock.setQuantity(stock.getQuantity() + dto.quantity());
        } else {
            if (stock.getQuantity() < dto.quantity()) {
                throw new InsufficientStockException("Insufficient stock");
            }
            stock.setQuantity(stock.getQuantity() - dto.quantity());
        }

        stockRepository.save(stock);
        StockMovement movement = stockMapper.toEntity(dto);
        movement.setUserId(userId);                               // 2. preenche o usuário
        StockMovement saved = stockMovementRepository.save(movement);

        return stockMapper.toResponse(saved);
    }



    @Transactional(readOnly = true)
    public StockResponseDto findByProductId(UUID productId) {
        Stock stock = stockRepository.findByProductId(productId)
                .orElseThrow(() -> new StockNotFoundException("Stock not found."));
        return stockMapper.toResponse(stock);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponseDto> findAll(UUID productId, Pageable pageable) {
        return stockMovementRepository.findByProductId(productId, pageable)
                .map(stockMapper::toResponse);
    }

    @Transactional
    public StockResponseDto updateMinimumStock(UUID productId, MinimumStockRequestDto dto) {
        Stock stock = stockRepository.findByProductId(productId)
                .orElseThrow(() -> new StockNotFoundException("Stock not found."));
        stock.setMinimumStock(dto.minimumStock());
        Stock saved = stockRepository.save(stock);

        return stockMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<StockResponseDto> findLowStock(Pageable pageable) {
        return stockRepository.findLowStock(pageable)
                .map(stockMapper::toResponse);
    }


    @Transactional(readOnly = true)
    public Page<StockResponseDto> findAll(Pageable pageable) {
        return stockRepository.findAll(pageable)
                .map(stockMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponseDto> searchMovements(
            UUID productId, MovementType type, UUID userId, LocalDate from, LocalDate to, Pageable pageable){
        if (from != null && to != null && from.isAfter(to)){
            throw new InvalidStockMovementException("Start date must not be after end date.");
        }
        LocalDateTime start = from != null ? from.atStartOfDay() : null;
        LocalDateTime end = to != null ? to.atTime(LocalTime.MAX) : null;

        return stockMovementRepository
                .search(productId, type, userId, start, end, pageable)
                .map(stockMapper::toResponse);
    }

    public byte[] generateMovementsPdf(UUID productId, MovementType type, UUID userId, LocalDate from, LocalDate to){
        if (from != null && to != null && from.isAfter(to)){
            throw new InvalidStockMovementException("Start date must not be after end date.");
        }

        LocalDateTime start = from != null ? from.atStartOfDay() : null;
        LocalDateTime end = to != null ? to.atTime(LocalTime.MAX) : null;

        Page<StockMovement> page = stockMovementRepository.search(productId, type, userId, start, end,
                PageRequest.of(0, MAX_REPORT_ROWS, Sort.by(Sort.Direction.DESC, "createdAt")));
        if (page.getTotalElements() > MAX_REPORT_ROWS){
            throw new InvalidStockMovementException("Too many results for a PDF. Narrow the filters (maximum" + MAX_REPORT_ROWS + ").");
        }

        List<StockMovement> movements = page.getContent();

        Map<UUID, String> names = productRepository
                .findAllById(movements.stream().map(StockMovement::getProductId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Product::getProductId, Product::getName));

        List<MovementReportRow> rows = movements.stream()
                .map(m -> new MovementReportRow(
                        m.getCreatedAt(),
                        names.getOrDefault(m.getProductId(), "Product not found"),
                        m.getType(),
                        m.getQuantity(),
                        m.getUserId().toString()))
                .toList();
        String filters = "Periodo:" + (from != null ? from : "inicio")
                + " a " + (to != null ? type: "todos");
        return movementPdfGenerator.generate(rows, filters);
    }


}
