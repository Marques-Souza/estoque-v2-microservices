package com.estoque.cadastro_service.repository;

import com.estoque.cadastro_service.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, UUID id);

    Page<Product> findByActiveTrueAndCategoryActiveTrue(org.springframework.data.domain.Pageable pageable);
    Page<Product> findByCategoryIdAndActiveTrueAndCategoryActiveTrue(UUID categoryId, Pageable pageable);

    @Query("""
    SELECT p
    FROM Product p
    WHERE (LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
       OR LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%')))
      AND p.active = true
      AND p.category.active = true
""")
    Page<Product> findBySearch(@Param("search") String search, org.springframework.data.domain.Pageable pageable);
}
