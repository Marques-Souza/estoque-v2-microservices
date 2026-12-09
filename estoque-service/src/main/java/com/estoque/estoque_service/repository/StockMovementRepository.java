package com.estoque.estoque_service.repository;

import com.estoque.estoque_service.enums.MovementType;
import com.estoque.estoque_service.model.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;

public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {

    Page<StockMovement> findByProductId(UUID productId, Pageable pageable);


    @Query("""
        SELECT m
        FROM StockMovement m
        WHERE (:productId IS NULL OR m.productId = :productId)
        AND (:type IS NULL OR m.type = :type)
        AND (:userId IS NULL OR m.userId = :userId)
        AND (:startDate IS NULL OR m.timestamp >= :startDate)
        AND (:endDate IS NULL OR m.timestamp <= :endDate)
""")
    Page<StockMovement> search(
            @Param("productId")UUID productId,
            @Param("type")MovementType type,
            @Param("userId") UUID userId,
            @Param("startDate")LocalDateTime startDate,
            @Param("endDate")LocalDateTime endDate,
            Pageable pageable);
}
