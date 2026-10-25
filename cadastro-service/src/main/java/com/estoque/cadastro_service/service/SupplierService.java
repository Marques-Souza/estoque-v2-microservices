package com.estoque.cadastro_service.service;

import com.estoque.cadastro_service.mapper.SupplierMapper;
import com.estoque.cadastro_service.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;
}
