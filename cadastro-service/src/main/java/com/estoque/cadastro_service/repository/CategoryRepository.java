package com.estoque.cadastro_service.repository;

import com.estoque.cadastro_service.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, UUID id);
    Page<Category> findAllByActiveTrue(Pageable pageable);


    @Query("""
        SELECT c
        FROM Category c
        WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
        AND c.active = true
    """)
    Page<Category> findBySearch(@Param("search") String search, Pageable pageable);
}
