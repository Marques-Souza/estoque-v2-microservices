package com.estoque.cadastro_service.controller;

import com.estoque.cadastro_service.dto.SupplierRequestDto;
import com.estoque.cadastro_service.dto.SupplierResponseDto;
import com.estoque.cadastro_service.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping
    public ResponseEntity<SupplierResponseDto> create(@Valid @RequestBody SupplierRequestDto dto){
        SupplierResponseDto response = supplierService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
