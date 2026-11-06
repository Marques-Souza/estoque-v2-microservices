package com.estoque.cadastro_service.service;

import com.estoque.cadastro_service.dto.ImageUploadResult;
import com.estoque.cadastro_service.dto.ProductRequestDto;
import com.estoque.cadastro_service.dto.ProductRequestUpdateDto;
import com.estoque.cadastro_service.dto.ProductResponseDto;
import com.estoque.cadastro_service.dto.summary.CategorySummaryDto;
import com.estoque.cadastro_service.event.ProductChangedEvent;
import com.estoque.cadastro_service.event.ProductEventPublisher;
import com.estoque.cadastro_service.exception.CategoryInactiveException;
import com.estoque.cadastro_service.exception.CategoryNotFoundException;
import com.estoque.cadastro_service.exception.ProductAlreadyExistsException;
import com.estoque.cadastro_service.exception.ProductNotFoundException;
import com.estoque.cadastro_service.mapper.ProductMapper;
import com.estoque.cadastro_service.model.Category;
import com.estoque.cadastro_service.model.Product;
import com.estoque.cadastro_service.repository.CategoryRepository;
import com.estoque.cadastro_service.repository.ProductRepository;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ImageService imageService;

    @Mock
    private ProductEventPublisher productEventPublisher;

    @InjectMocks
    private ProductService productService;

    private UUID id;
    private UUID categoryId;
    private ProductRequestDto requestDto;
    private ProductRequestUpdateDto updateDto;
    private Category category;
    private Product product;
    private ProductResponseDto responseDto;
    private MultipartFile file;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        categoryId = UUID.randomUUID();
        requestDto = new ProductRequestDto("Notebook", "NOTE-001", new BigDecimal("3500.00"), categoryId);
        updateDto = new ProductRequestUpdateDto("Notebook atualizado", null, null, null);
        file = new MockMultipartFile("file", "product.png", "image/png", new byte[]{1, 2, 3});

        category = new Category();
        category.setId(categoryId);
        category.setName("Informática");
        category.setDescription("Produtos de informática");
        category.setActive(true);

        product = new Product();
        product.setId(id);
        product.setName("Notebook");
        product.setCode("NOTE-001");
        product.setUnitPrice(new BigDecimal("3500.00"));
        product.setActive(true);
        product.setCategory(category);
        product.setImageUrl("https://example.com/product.png");
        product.setImagePublicId("products/product");

        responseDto = new ProductResponseDto(
                id,
                "Notebook",
                "NOTE-001",
                new BigDecimal("3500.00"),
                true,
                new CategorySummaryDto(categoryId, "Informática"),
                "https://example.com/product.png"
        );
    }

    // ---------- CREATE ----------

    @Test
    void shouldThrowWhenCodeAlreadyExists() {
        when(productRepository.existsByCode(requestDto.code())).thenReturn(true);

        assertThrows(ProductAlreadyExistsException.class, () -> productService.create(requestDto, file));

        verify(productRepository, never()).save(any());
        verify(categoryRepository, never()).findById(any());
        verify(imageService, never()).store(any(), anyString());
    }

    @Test
    void shouldThrowWhenCreatingProductWithNonexistentCategory() {
        when(productRepository.existsByCode(requestDto.code())).thenReturn(false);
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> productService.create(requestDto, file));

        verify(productRepository, never()).save(any());
        verify(imageService, never()).store(any(), anyString());
    }

    @Test
    void shouldThrowWhenCreatingProductWithInactiveCategory() {
        category.setActive(false);
        when(productRepository.existsByCode(requestDto.code())).thenReturn(false);
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));

        assertThrows(CategoryNotFoundException.class, () -> productService.create(requestDto, file));

        verify(productRepository, never()).save(any());
        verify(imageService, never()).store(any(), anyString());
    }

    @Test
    void shouldCreateProductWhenDataIsValid() {
        ImageUploadResult image = new ImageUploadResult(
                "https://example.com/product.png",
                "products/product"
        );
        when(productRepository.existsByCode(requestDto.code())).thenReturn(false);
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(productMapper.toEntity(requestDto)).thenReturn(product);
        when(imageService.store(file, "products")).thenReturn(image);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        ProductResponseDto result = productService.create(requestDto, file);

        assertEquals(responseDto, result);
        assertEquals(category, product.getCategory());
        assertEquals(image.url(), product.getImageUrl());
        assertEquals(image.publicId(), product.getImagePublicId());
        verify(productRepository).save(product);
        verify(productEventPublisher).publish(
                new ProductChangedEvent(id, product.getName(), product.isActive())
        );
    }

    // ---------- FIND BY ID ----------

    @Test
    void shouldReturnProductWhenIdExists() {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        ProductResponseDto result = productService.findById(id);

        assertEquals(responseDto, result);
    }

    @Test
    void shouldThrowNotFoundWhenIdDoesNotExist() {
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.findById(id));
    }

    // ---------- FIND ALL ----------

    @Test
    void shouldReturnActiveProductsWithPagination() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Product> products = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepository.findByActiveTrueAndCategoryActiveTrue(pageable)).thenReturn(products);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        Page<ProductResponseDto> result = productService.findAll(null, pageable);

        assertEquals(List.of(responseDto), result.getContent());
        assertEquals(1, result.getTotalElements());
        verify(productRepository).findByActiveTrueAndCategoryActiveTrue(pageable);
    }

    @Test
    void shouldReturnMatchingProductsWithPagination() {
        String search = "Notebook";
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Product> products = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepository.findBySearch(search, pageable)).thenReturn(products);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        Page<ProductResponseDto> result = productService.findAll(search, pageable);

        assertEquals(List.of(responseDto), result.getContent());
        assertEquals(1, result.getTotalElements());
        verify(productRepository).findBySearch(search, pageable);
    }

    @Test
    void shouldReturnActiveProductsWhenSearchIsBlank() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Product> products = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepository.findByActiveTrueAndCategoryActiveTrue(pageable)).thenReturn(products);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        productService.findAll("   ", pageable);

        verify(productRepository).findByActiveTrueAndCategoryActiveTrue(pageable);
        verify(productRepository, never()).findBySearch(anyString(), any());
    }

    // ---------- UPDATE ----------

    @Test
    void shouldThrowNotFoundWhenUpdatingNonexistentProduct() {
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.update(id, updateDto, null));
        verify(productMapper, never()).updateEntity(any(), any());
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingInactiveProduct() {
        product.setActive(false);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        assertThrows(ProductNotFoundException.class, () -> productService.update(id, updateDto, null));
        verify(productMapper, never()).updateEntity(any(), any());
    }

    @Test
    void shouldThrowWhenUpdatingProductWithNonexistentCategory() {
        ProductRequestUpdateDto updateWithCategory = new ProductRequestUpdateDto(
                null,
                null,
                null,
                UUID.randomUUID()
        );
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(updateWithCategory.categoryId())).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class,
                () -> productService.update(id, updateWithCategory, null));

        verify(productMapper).updateEntity(updateWithCategory, product);
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenUpdatingProductWithInactiveCategory() {
        UUID newCategoryId = UUID.randomUUID();
        Category inactiveCategory = new Category();
        inactiveCategory.setId(newCategoryId);
        inactiveCategory.setActive(false);
        ProductRequestUpdateDto updateWithCategory = new ProductRequestUpdateDto(null, null, null, newCategoryId);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(newCategoryId)).thenReturn(Optional.of(inactiveCategory));

        assertThrows(CategoryNotFoundException.class,
                () -> productService.update(id, updateWithCategory, null));

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldUpdateProductWithoutReplacingImageWhenFileIsMissing() {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.saveAndFlush(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        ProductResponseDto result = productService.update(id, updateDto, null);

        assertEquals(responseDto, result);
        verify(productMapper).updateEntity(updateDto, product);
        verify(productRepository).saveAndFlush(product);
        verify(productEventPublisher).publish(
                new ProductChangedEvent(id, product.getName(), product.isActive())
        );
        verify(imageService, never()).store(any(), anyString());
        verify(imageService, never()).delete(anyString());
    }

    @Test
    void shouldUpdateProductCategoryWhenCategoryIdIsProvided() {
        UUID newCategoryId = UUID.randomUUID();
        Category newCategory = new Category();
        newCategory.setId(newCategoryId);
        newCategory.setName("Periféricos");
        newCategory.setActive(true);
        ProductRequestUpdateDto updateWithCategory = new ProductRequestUpdateDto(null, null, null, newCategoryId);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(newCategoryId)).thenReturn(Optional.of(newCategory));
        when(productRepository.saveAndFlush(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        productService.update(id, updateWithCategory, null);

        assertEquals(newCategory, product.getCategory());
        verify(categoryRepository).findById(newCategoryId);
    }

    @Test
    void shouldReplaceProductImageAndDeletePreviousImage() {
        ImageUploadResult image = new ImageUploadResult(
                "https://example.com/new-product.png",
                "products/new-product"
        );
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(imageService.store(file, "products")).thenReturn(image);
        when(productRepository.saveAndFlush(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        productService.update(id, updateDto, file);

        assertEquals(image.url(), product.getImageUrl());
        assertEquals(image.publicId(), product.getImagePublicId());
        verify(imageService).delete("products/product");
    }

    // ---------- DELETE ----------

    @Test
    void shouldSoftDeleteProductWhenIdExists() {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        productService.delete(id);

        assertFalse(product.isActive());
        verify(productRepository).save(product);
        verify(productEventPublisher).publish(
                new ProductChangedEvent(id, product.getName(), false)
        );
    }

    @Test
    void shouldThrowNotFoundWhenDeletingNonexistentProduct() {
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.delete(id));
        verify(productRepository, never()).save(any());
    }

    // ---------- REACTIVATE ----------

    @Test
    void shouldReactivateProductWhenIdExistsAndCategoryIsActive() {
        product.setActive(false);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        ProductResponseDto result = productService.reactivate(id);

        assertEquals(responseDto, result);
        assertTrue(product.isActive());
        verify(productRepository).save(product);
        verify(productEventPublisher).publish(
                new ProductChangedEvent(id, product.getName(), true)
        );
        verify(productMapper).toResponse(product);
    }

    @Test
    void shouldThrowNotFoundWhenReactivatingNonexistentProduct() {
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.reactivate(id));
        verify(productRepository, never()).save(any());
        verify(productMapper, never()).toResponse(any());
    }

    @Test
    void shouldThrowWhenReactivatingProductWithInactiveCategory() {
        product.setActive(false);
        category.setActive(false);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        assertThrows(CategoryInactiveException.class, () -> productService.reactivate(id));
        assertFalse(product.isActive());
        verify(productRepository, never()).save(any());
        verify(productMapper, never()).toResponse(any());
    }
}
