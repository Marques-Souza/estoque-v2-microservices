package com.estoque.cadastro_service.controller;

import com.estoque.cadastro_service.dto.ClientResponseDto;
import com.estoque.cadastro_service.dto.SupplierRequestDto;
import com.estoque.cadastro_service.dto.SupplierRequestUpdateDto;
import com.estoque.cadastro_service.dto.SupplierResponseDto;
import com.estoque.cadastro_service.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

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

    @GetMapping("/{id}")
    public ResponseEntity<SupplierResponseDto> findById(@PathVariable UUID id){
        SupplierResponseDto response = supplierService.findById(id);
        return  ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<SupplierResponseDto>> findAll(
            @RequestHeader(value = "search", required = false) String search,
            @PageableDefault(page = 0, size = 10, sort = "name") Pageable pageable){
        Page<SupplierResponseDto> response = supplierService.findAll(search, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupplierResponseDto> update(@PathVariable UUID id, @RequestBody SupplierRequestUpdateDto dto){
        SupplierResponseDto response = supplierService.update(id, dto);
        return ResponseEntity.ok(response);
    }
}
