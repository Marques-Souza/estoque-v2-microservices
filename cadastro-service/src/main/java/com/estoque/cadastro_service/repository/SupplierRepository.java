package com.estoque.cadastro_service.repository;

import com.estoque.cadastro_service.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SupplierRepository extends JpaRepository<Supplier, UUID> {
    boolean existsByEmail(String email);
    boolean existsByCnpj(String cnpj);

}
