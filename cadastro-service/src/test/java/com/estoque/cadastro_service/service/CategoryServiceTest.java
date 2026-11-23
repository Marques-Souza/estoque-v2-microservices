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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private ImageService imageService;

    @InjectMocks
    private CategoryService categoryService;

    private UUID id;
    private CategoryRequestDto requestDto;
    private CategoryRequestUpdateDto updateDto;
    private Category category;
    private CategoryResponseDto responseDto;
    private MultipartFile file;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        requestDto = new CategoryRequestDto("Eletrônicos", "Produtos eletrônicos");
        updateDto = new CategoryRequestUpdateDto("Informática", null);
        file = new MockMultipartFile("file", "category.png", "image/png", new byte[]{1, 2, 3});

        category = new Category();
        category.setId(id);
        category.setName("Eletrônicos");
        category.setDescription("Produtos eletrônicos");
        category.setActive(true);
        category.setImageUrl("https://example.com/category.png");
        category.setImagePublicId("categories/category");

        responseDto = new CategoryResponseDto(
                id,
                "Eletrônicos",
                "Produtos eletrônicos",
                true,
                "https://example.com/category.png"
        );
    }

    // ---------- CREATE ----------

    @Test
    void shouldThrowWhenNameAlreadyExists() {
        when(categoryRepository.existsByName(requestDto.name())).thenReturn(true);

        assertThrows(CategoryAlreadyExistsException.class, () -> categoryService.create(requestDto, file));

        verify(categoryRepository, never()).save(any());
        verify(imageService, never()).store(any(), anyString());
    }

    @Test
    void shouldCreateCategoryWhenDataIsValid() {
        ImageUploadResult image = new ImageUploadResult(
                "https://example.com/category.png",
                "categories/category"
        );
        when(categoryRepository.existsByName(requestDto.name())).thenReturn(false);
        when(categoryMapper.toEntity(requestDto)).thenReturn(category);
        when(imageService.store(file, "categories")).thenReturn(image);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        CategoryResponseDto result = categoryService.create(requestDto, file);

        assertEquals(responseDto, result);
        assertEquals(image.url(), category.getImageUrl());
        assertEquals(image.publicId(), category.getImagePublicId());
        verify(categoryRepository).save(category);
    }

    // ---------- FIND BY ID ----------

    @Test
    void shouldReturnCategoryWhenIdExists() {
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        CategoryResponseDto result = categoryService.findById(id);

        assertEquals(responseDto, result);
    }

    @Test
    void shouldThrowNotFoundWhenIdDoesNotExist() {
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> categoryService.findById(id));
    }

    // ---------- FIND ALL ----------

    @Test
    void shouldReturnAllActiveCategoriesWithPagination() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Category> categories = new PageImpl<>(List.of(category), pageable, 1);
        when(categoryRepository.findAllByActiveTrue(pageable)).thenReturn(categories);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        Page<CategoryResponseDto> result = categoryService.findAll(null, pageable);

        assertEquals(List.of(responseDto), result.getContent());
        assertEquals(1, result.getTotalElements());
        verify(categoryRepository).findAllByActiveTrue(pageable);
    }

    @Test
    void shouldReturnMatchingCategoriesWithPagination() {
        String search = "Eletrônicos";
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Category> categories = new PageImpl<>(List.of(category), pageable, 1);
        when(categoryRepository.findBySearch(search, pageable)).thenReturn(categories);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        Page<CategoryResponseDto> result = categoryService.findAll(search, pageable);

        assertEquals(List.of(responseDto), result.getContent());
        assertEquals(1, result.getTotalElements());
        verify(categoryRepository).findBySearch(search, pageable);
    }

    @Test
    void shouldReturnAllActiveCategoriesWhenSearchIsBlank() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Category> categories = new PageImpl<>(List.of(category), pageable, 1);
        when(categoryRepository.findAllByActiveTrue(pageable)).thenReturn(categories);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        categoryService.findAll("   ", pageable);

        verify(categoryRepository).findAllByActiveTrue(pageable);
        verify(categoryRepository, never()).findBySearch(anyString(), any());
    }

    // ---------- UPDATE ----------

    @Test
    void shouldThrowNotFoundWhenUpdatingNonexistentCategory() {
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> categoryService.update(id, updateDto, null));
        verify(categoryMapper, never()).updateEntity(any(), any());
    }

    @Test
    void shouldThrowWhenUpdatingWithNameAlreadyInUse() {
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameAndIdNot(updateDto.name(), id)).thenReturn(true);

        assertThrows(CategoryAlreadyExistsException.class, () -> categoryService.update(id, updateDto, null));

        verify(categoryMapper, never()).updateEntity(any(), any());
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void shouldUpdateCategoryWithoutReplacingImageWhenFileIsMissing() {
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameAndIdNot(updateDto.name(), id)).thenReturn(false);
        when(categoryRepository.saveAndFlush(category)).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        CategoryResponseDto result = categoryService.update(id, updateDto, null);

        assertEquals(responseDto, result);
        verify(categoryMapper).updateEntity(updateDto, category);
        verify(categoryRepository).saveAndFlush(category);
        verify(imageService, never()).store(any(), anyString());
        verify(imageService, never()).delete(anyString());
    }

    @Test
    void shouldReplaceCategoryImageAndDeletePreviousImage() {
        ImageUploadResult image = new ImageUploadResult(
                "https://example.com/new-category.png",
                "categories/new-category"
        );
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameAndIdNot(updateDto.name(), id)).thenReturn(false);
        when(imageService.store(file, "categories")).thenReturn(image);
        when(categoryRepository.saveAndFlush(category)).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        categoryService.update(id, updateDto, file);

        assertEquals(image.url(), category.getImageUrl());
        assertEquals(image.publicId(), category.getImagePublicId());
        verify(categoryRepository).saveAndFlush(category);
        verify(imageService).delete("categories/category");
    }

    // ---------- DELETE ----------

    @Test
    void shouldSoftDeleteCategoryWhenIdExists() {
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));

        categoryService.delete(id);

        assertFalse(category.isActive());
        verify(categoryRepository).save(category);
    }

    @Test
    void shouldThrowNotFoundWhenDeletingNonexistentCategory() {
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> categoryService.delete(id));
        verify(categoryRepository, never()).save(any());
    }

    // ---------- REACTIVATE ----------

    @Test
    void shouldReactivateCategoryWhenIdExists() {
        category.setActive(false);
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        CategoryResponseDto result = categoryService.reactivate(id);

        assertEquals(responseDto, result);
        assertTrue(category.isActive());
        verify(categoryRepository).save(category);
        verify(categoryMapper).toResponse(category);
    }

    @Test
    void shouldThrowNotFoundWhenReactivatingNonexistentCategory() {
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> categoryService.reactivate(id));
        verify(categoryRepository, never()).save(any());
        verify(categoryMapper, never()).toResponse(any());
    }
}
