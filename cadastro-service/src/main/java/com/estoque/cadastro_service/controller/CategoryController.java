package com.estoque.cadastro_service.controller;

import com.estoque.cadastro_service.dto.CategoryRequestDto;
import com.estoque.cadastro_service.dto.CategoryRequestUpdateDto;
import com.estoque.cadastro_service.dto.CategoryResponseDto;
import com.estoque.cadastro_service.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

    @GetMapping
    public ResponseEntity<Page<CategoryResponseDto>> findAll(
            @RequestParam(required = false) String search,
            @PageableDefault(page = 0, size = 10, sort = "name") Pageable pageable){
        Page<CategoryResponseDto> response = categoryService.findAll(search, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CategoryResponseDto> update(
            @PathVariable UUID id,
            @Valid @ModelAttribute CategoryRequestUpdateDto dto,
            @RequestPart(value = "file", required = false) MultipartFile file
            ){
        CategoryResponseDto response = categoryService.update(id, dto, file);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> delete(@PathVariable UUID id){
        categoryService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<CategoryResponseDto> reactivate(@PathVariable UUID id){
        CategoryResponseDto response = categoryService.reactivate(id);
        return ResponseEntity.ok(response);
    }

}
