package com.estoque.cadastro_service.controller;

import com.estoque.cadastro_service.dto.ProductRequestDto;
import com.estoque.cadastro_service.dto.ProductResponseDto;
import com.estoque.cadastro_service.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponseDto> create (
            @ModelAttribute @Valid ProductRequestDto dto,
            @RequestPart("file") MultipartFile file){
        ProductResponseDto response = productService.create(dto, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
