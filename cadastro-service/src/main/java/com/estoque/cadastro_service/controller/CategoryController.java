package com.estoque.cadastro_service.controller;

import com.estoque.cadastro_service.dto.CategoryRequestDto;
import com.estoque.cadastro_service.dto.CategoryResponseDto;
import com.estoque.cadastro_service.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CategoryResponseDto> create(
            @ModelAttribute @Valid CategoryRequestDto dto,
            @RequestPart("file") MultipartFile file){
        CategoryResponseDto response = categoryService.create(dto, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> findById(@PathVariable UUID id){
        CategoryResponseDto response = categoryService.findById(id);
        return ResponseEntity.ok(response);
    }

}
