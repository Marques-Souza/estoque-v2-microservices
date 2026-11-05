package com.estoque.estoque_service.service;

import com.estoque.estoque_service.mapper.StockMapper;
import com.estoque.estoque_service.repository.StockMovementRepository;
import com.estoque.estoque_service.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;
    private final StockMapper stockMapper;
}
