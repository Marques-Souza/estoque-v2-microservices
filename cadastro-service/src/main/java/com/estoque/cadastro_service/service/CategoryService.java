package com.estoque.cadastro_service.service;

import com.estoque.cadastro_service.dto.CategoryRequestDto;
import com.estoque.cadastro_service.dto.CategoryResponseDto;
import com.estoque.cadastro_service.mapper.CategoryMapper;
import com.estoque.cadastro_service.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ImageService imageService;


}
