package com.estoque.cadastro_service.service;

import com.estoque.cadastro_service.dto.CategoryRequestDto;
import com.estoque.cadastro_service.dto.CategoryRequestUpdateDto;
import com.estoque.cadastro_service.dto.CategoryResponseDto;
import com.estoque.cadastro_service.dto.ImageUploadResult;
import com.estoque.cadastro_service.exception.CategoryAlreadyExistsException;
import com.estoque.cadastro_service.exception.CategoryNotFoundException;
import com.estoque.cadastro_service.mapper.CategoryMapper;
import com.estoque.cadastro_service.model.Category;
import com.estoque.cadastro_service.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ImageService imageService;


    @Transactional
    public CategoryResponseDto create (CategoryRequestDto dto, MultipartFile file){
       if (categoryRepository.existsByName(dto.name())){
           throw new CategoryAlreadyExistsException("Category already registered.");
       }

        Category category = categoryMapper.toEntity(dto);
        ImageUploadResult image = imageService.store(file, "categories");
        category.setImageUrl(image.url());
        category.setImagePublicId(image.publicId());
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CategoryResponseDto findById(UUID id){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found."));
        return categoryMapper.toResponse(category);
    }

    @Transactional(readOnly = true)
    public Page<CategoryResponseDto> findAll(String search, Pageable pageable){
        Page<Category> categories;
        if (search != null && !search.isBlank()){
            categories = categoryRepository.findBySearch(search, pageable);
        }else {
            categories = categoryRepository.findAllByActiveTrue(pageable);
        }
        return categories.map(categoryMapper::toResponse);
    }

    @Transactional
    public CategoryResponseDto update (UUID id, CategoryRequestUpdateDto dto, MultipartFile file){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found."));
        if (dto.name() != null && categoryRepository.existsByNameAndIdNot(dto.name(), id)){
            throw new CategoryAlreadyExistsException("Category already registered.");
        }
        categoryMapper.updateEntity(dto, category);

        String oldImagePublicId = null;
        if (file != null && !file.isEmpty()) {
            oldImagePublicId = category.getImagePublicId();

            ImageUploadResult image = imageService.store(file, "categories");
            category.setImageUrl(image.url());
            category.setImagePublicId(image.publicId());
        }
        Category saved = categoryRepository.saveAndFlush(category);
        if (oldImagePublicId != null){
            imageService.delete(oldImagePublicId);
        }
        return categoryMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found."));
        category.setActive(false);
        categoryRepository.save(category);
    }

    @Transactional
    public CategoryResponseDto reactivate(UUID id){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found."));
        category.setActive(true);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }

}
