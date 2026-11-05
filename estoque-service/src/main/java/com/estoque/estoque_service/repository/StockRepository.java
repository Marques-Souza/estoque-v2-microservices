package com.estoque.estoque_service.repository;

import com.estoque.estoque_service.model.Stock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface StockRepository extends JpaRepository<Stock, UUID> {
    Optional<Stock> findByProductId(UUID productId);

    Page<Stock> findByQuantityLessThanEqualMinimumStock(Pageable pageable);

    @Query("""
        SELECT s
        FROM Stock s
        WHERE s.quantity <= s.minimumStock
""")
    Page<Stock> findLowStock(Pageable pageable);

}
