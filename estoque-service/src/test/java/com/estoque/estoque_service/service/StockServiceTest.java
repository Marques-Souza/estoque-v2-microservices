package com.estoque.estoque_service.service;

import com.estoque.estoque_service.dto.StockMovementRequestDto;
import com.estoque.estoque_service.dto.StockMovementResponseDto;
import com.estoque.estoque_service.dto.StockResponseDto;
import com.estoque.estoque_service.dto.MinimumStockRequestDto;
import com.estoque.estoque_service.enums.MovementType;
import com.estoque.estoque_service.exception.InsufficientStockException;
import com.estoque.estoque_service.exception.InvalidStockMovementException;
import com.estoque.estoque_service.exception.StockNotFoundException;
import com.estoque.estoque_service.mapper.StockMapper;
import com.estoque.estoque_service.model.Stock;
import com.estoque.estoque_service.model.StockMovement;
import com.estoque.estoque_service.repository.StockMovementRepository;
import com.estoque.estoque_service.repository.StockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StockServiceTest {

    @Mock
    private StockRepository stockRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private StockMapper stockMapper;

    @InjectMocks
    private StockService stockService;

    private UUID productId;
    private UUID userId;
    private Stock stock;
    private StockMovement movement;
    private StockMovementResponseDto movementResponseDto;
    private StockResponseDto stockResponseDto;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        userId = UUID.randomUUID();

        stock = new Stock();
        stock.setId(UUID.randomUUID());
        stock.setProductId(productId);
        stock.setQuantity(10);
        stock.setMinimumStock(2);

        movement = new StockMovement();
        movement.setId(UUID.randomUUID());
        movement.setProductId(productId);
        movement.setUserId(userId);
        movement.setType(MovementType.ENTRY);
        movement.setQuantity(5);
        movement.setCreatedAt(LocalDateTime.now());

        movementResponseDto = new StockMovementResponseDto(
                movement.getId(),
                productId,
                MovementType.ENTRY,
                5,
                userId,
                movement.getCreatedAt()
        );

        stockResponseDto = new StockResponseDto(
                stock.getId(),
                productId,
                10,
                2
        );
    }

    // ---------- CREATE ----------

    @Test
    void shouldCreateStockAndMovementWhenFirstEntryIsRegistered() {
        StockMovementRequestDto requestDto = new StockMovementRequestDto(
                productId, userId, MovementType.ENTRY, 5);
        when(stockRepository.findByProductId(productId)).thenReturn(Optional.empty());
        when(stockRepository.save(any(Stock.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(stockMapper.toEntity(requestDto)).thenReturn(movement);
        when(stockMovementRepository.save(movement)).thenReturn(movement);
        when(stockMapper.toResponse(movement)).thenReturn(movementResponseDto);

        StockMovementResponseDto result = stockService.create(requestDto);

        ArgumentCaptor<Stock> stockCaptor = ArgumentCaptor.forClass(Stock.class);
        verify(stockRepository).save(stockCaptor.capture());
        assertEquals(productId, stockCaptor.getValue().getProductId());
        assertEquals(5, stockCaptor.getValue().getQuantity());
        assertEquals(movementResponseDto, result);
        verify(stockMovementRepository).save(movement);
    }

    @Test
    void shouldIncreaseStockWhenEntryIsRegistered() {
        StockMovementRequestDto requestDto = new StockMovementRequestDto(
                productId, userId, MovementType.ENTRY, 5);
        when(stockRepository.findByProductId(productId)).thenReturn(Optional.of(stock));
        when(stockRepository.save(stock)).thenReturn(stock);
        when(stockMapper.toEntity(requestDto)).thenReturn(movement);
        when(stockMovementRepository.save(movement)).thenReturn(movement);
        when(stockMapper.toResponse(movement)).thenReturn(movementResponseDto);

        stockService.create(requestDto);

        assertEquals(15, stock.getQuantity());
        verify(stockRepository).save(stock);
        verify(stockMovementRepository).save(movement);
    }

    @Test
    void shouldDecreaseStockWhenExitIsRegistered() {
        StockMovementRequestDto requestDto = new StockMovementRequestDto(
                productId, userId, MovementType.EXIT, 5);
        movement.setType(MovementType.EXIT);
        StockMovementResponseDto exitResponseDto = new StockMovementResponseDto(
                movement.getId(),
                productId,
                MovementType.EXIT,
                5,
                userId,
                movement.getCreatedAt()
        );
        when(stockRepository.findByProductId(productId)).thenReturn(Optional.of(stock));
        when(stockRepository.save(stock)).thenReturn(stock);
        when(stockMapper.toEntity(requestDto)).thenReturn(movement);
        when(stockMovementRepository.save(movement)).thenReturn(movement);
        when(stockMapper.toResponse(movement)).thenReturn(exitResponseDto);

        StockMovementResponseDto result = stockService.create(requestDto);

        assertEquals(5, stock.getQuantity());
        assertEquals(MovementType.EXIT, result.type());
        verify(stockRepository).save(stock);
        verify(stockMovementRepository).save(movement);
    }

    @Test
    void shouldThrowWhenExitExceedsAvailableStock() {
        StockMovementRequestDto requestDto = new StockMovementRequestDto(
                productId, userId, MovementType.EXIT, 15);
        when(stockRepository.findByProductId(productId)).thenReturn(Optional.of(stock));

        assertThrows(InsufficientStockException.class, () -> stockService.create(requestDto));

        verify(stockRepository, never()).save(any());
        verify(stockMovementRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenExitIsRegisteredWithoutStock() {
        StockMovementRequestDto requestDto = new StockMovementRequestDto(
                productId, userId, MovementType.EXIT, 1);
        when(stockRepository.findByProductId(productId)).thenReturn(Optional.empty());

        assertThrows(InsufficientStockException.class, () -> stockService.create(requestDto));

        verify(stockRepository, never()).save(any());
        verify(stockMovementRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenMovementTypeIsMissing() {
        StockMovementRequestDto requestDto = new StockMovementRequestDto(
                productId, userId, null, 1);

        assertThrows(InvalidStockMovementException.class, () -> stockService.create(requestDto));

        verify(stockRepository, never()).findByProductId(any());
        verify(stockMovementRepository, never()).save(any());
    }

    // ---------- FIND BY PRODUCT ID ----------

    @Test
    void shouldReturnStockWhenProductHasStock() {
        when(stockRepository.findByProductId(productId)).thenReturn(Optional.of(stock));
        when(stockMapper.toResponse(stock)).thenReturn(stockResponseDto);

        StockResponseDto result = stockService.findByProductId(productId);

        assertEquals(stockResponseDto, result);
    }

    @Test
    void shouldThrowNotFoundWhenProductHasNoStock() {
        when(stockRepository.findByProductId(productId)).thenReturn(Optional.empty());

        assertThrows(StockNotFoundException.class, () -> stockService.findByProductId(productId));
    }

    // ---------- FIND ALL ----------

    @Test
    void shouldReturnProductMovementsWithPagination() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<StockMovement> movements = new PageImpl<>(List.of(movement), pageable, 1);
        when(stockMovementRepository.findByProductId(productId, pageable)).thenReturn(movements);
        when(stockMapper.toResponse(movement)).thenReturn(movementResponseDto);

        Page<StockMovementResponseDto> result = stockService.findAll(productId, pageable);

        assertEquals(List.of(movementResponseDto), result.getContent());
        assertEquals(1, result.getTotalElements());
        verify(stockMovementRepository).findByProductId(productId, pageable);
    }

    @Test
    void shouldReturnAllStocksWithPagination() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Stock> stocks = new PageImpl<>(List.of(stock), pageable, 1);
        when(stockRepository.findAll(pageable)).thenReturn(stocks);
        when(stockMapper.toResponse(stock)).thenReturn(stockResponseDto);

        Page<StockResponseDto> result = stockService.findAll(pageable);

        assertEquals(List.of(stockResponseDto), result.getContent());
        assertEquals(1, result.getTotalElements());
        verify(stockRepository).findAll(pageable);
    }

    @Test
    void shouldReturnLowStocksWithPagination() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Stock> stocks = new PageImpl<>(List.of(stock), pageable, 1);
        when(stockRepository.findLowStock(pageable)).thenReturn(stocks);
        when(stockMapper.toResponse(stock)).thenReturn(stockResponseDto);

        Page<StockResponseDto> result = stockService.findLowStock(pageable);

        assertEquals(List.of(stockResponseDto), result.getContent());
        assertEquals(1, result.getTotalElements());
        verify(stockRepository).findLowStock(pageable);
    }

    @Test
    void shouldUpdateMinimumStockWhenProductHasStock() {
        MinimumStockRequestDto requestDto = new MinimumStockRequestDto(5);
        StockResponseDto updatedResponseDto = new StockResponseDto(
                stock.getId(),
                productId,
                10,
                5
        );
        when(stockRepository.findByProductId(productId)).thenReturn(Optional.of(stock));
        when(stockRepository.save(stock)).thenReturn(stock);
        when(stockMapper.toResponse(stock)).thenReturn(updatedResponseDto);

        StockResponseDto result = stockService.updateMinimumStock(productId, requestDto);

        assertEquals(5, stock.getMinimumStock());
        assertEquals(updatedResponseDto, result);
        verify(stockRepository).save(stock);
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingMinimumStockForMissingProduct() {
        MinimumStockRequestDto requestDto = new MinimumStockRequestDto(5);
        when(stockRepository.findByProductId(productId)).thenReturn(Optional.empty());

        assertThrows(StockNotFoundException.class,
                () -> stockService.updateMinimumStock(productId, requestDto));

        verify(stockRepository, never()).save(any());
    }
}
