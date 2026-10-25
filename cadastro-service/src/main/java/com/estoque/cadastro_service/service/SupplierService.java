package com.estoque.cadastro_service.service;

import com.estoque.cadastro_service.dto.SupplierRequestDto;
import com.estoque.cadastro_service.dto.SupplierRequestUpdateDto;
import com.estoque.cadastro_service.dto.SupplierResponseDto;
import com.estoque.cadastro_service.exception.ClientNotFoundException;
import com.estoque.cadastro_service.exception.SupplierAlreadyExistsException;
import com.estoque.cadastro_service.exception.SupplierNotFoundException;
import com.estoque.cadastro_service.mapper.SupplierMapper;
import com.estoque.cadastro_service.model.Supplier;
import com.estoque.cadastro_service.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;

    @Transactional
    public SupplierResponseDto create(SupplierRequestDto dto){
        if (supplierRepository.existsByEmail(dto.email())){
            throw new SupplierAlreadyExistsException("Email already registered.");
        }

        if (supplierRepository.existsByCnpj(dto.cnpj())){
            throw  new SupplierAlreadyExistsException("CNPJ already registered.");
        }

        Supplier supplier = supplierMapper.toEntity(dto);
        Supplier saved = supplierRepository.save(supplier);
        return supplierMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public SupplierResponseDto findById(UUID id){
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException("Supplier not found."));
        return supplierMapper.toResponse(supplier);
    }

    @Transactional(readOnly = true)
    public Page<SupplierResponseDto> findAll(String search, Pageable pageable){
        Page<Supplier> suppliers = supplierRepository.findAll(pageable);

        if (search != null && !search.isBlank()){
            suppliers = supplierRepository.findBySearch(search, pageable);
        }

        return  suppliers.map(supplierMapper::toResponse);
    }

    @Transactional
    public SupplierResponseDto update (UUID id, SupplierRequestUpdateDto dto){
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException("Supplier not found."));
        supplierMapper.updateEntity(dto, supplier);
        Supplier saved = supplierRepository.save(supplier);
        return supplierMapper.toResponse(saved);
    }
}
