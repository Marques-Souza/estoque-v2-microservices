package com.estoque.cadastro_service.service;

import com.estoque.cadastro_service.dto.ImageUploadResult;
import com.estoque.cadastro_service.dto.ProductRequestDto;
import com.estoque.cadastro_service.dto.ProductRequestUpdateDto;
import com.estoque.cadastro_service.dto.ProductResponseDto;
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
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private final ImageService imageService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public ProductResponseDto create(ProductRequestDto dto, MultipartFile file){
        if (productRepository.existsByCode(dto.code())){
            throw new ProductAlreadyExistsException("Product code already registered.");
        }
        Category category = categoryRepository.findById(dto.categoryId())
                .filter(Category::isActive)
                .orElseThrow(() -> new CategoryNotFoundException("Active category not found."));
        Product product = productMapper.toEntity(dto);
        ImageUploadResult image = imageService.store(file, "products");
        product.setCategory(category);
        product.setImageUrl(image.url());
        product.setImagePublicId(image.publicId());

        Product saved = productRepository.save(product);
        eventPublisher.publishEvent(
                new ProductChangedEvent(saved.getId(), saved.getName(), saved.isActive())
        );
        return productMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProductResponseDto findById(UUID id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found."));
        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDto> findAll(String search, Pageable pageable){
        Page<Product> products;
        if (search != null && !search.isBlank()){
            products = productRepository.findBySearch(search, pageable);
        }else {
            products = productRepository.findByActiveTrueAndCategoryActiveTrue(pageable);
        }
        return products.map(productMapper::toResponse);
    }



    @Transactional
    public ProductResponseDto update(UUID id, ProductRequestUpdateDto dto, MultipartFile file){
        Product product = productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException("Active product not found."));

        if (dto.code() != null && productRepository.existsByCodeAndIdNot(dto.code(), id)){
            throw new ProductAlreadyExistsException("Product code already registered.");
        }
        productMapper.updateEntity(dto, product);


       if (dto.categoryId() != null){
           Category category = categoryRepository.findById(dto.categoryId())
                   .filter(Category::isActive)
                   .orElseThrow(() -> new CategoryNotFoundException("Active category not found."));
           product.setCategory(category);
       }
        String oldImagePublicId = null;
        if (file != null && !file.isEmpty()) {
            oldImagePublicId = product.getImagePublicId();

            ImageUploadResult image = imageService.store(file, "products");
            product.setImageUrl(image.url());
            product.setImagePublicId(image.publicId());
        }

        Product saved = productRepository.saveAndFlush(product);

        if (oldImagePublicId != null) {
            imageService.delete(oldImagePublicId);
        }

        eventPublisher.publishEvent(
                new ProductChangedEvent(saved.getId(), saved.getName(), saved.isActive())
        );
        return productMapper.toResponse(saved);
    }


    @Transactional
    public void delete(UUID id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found."));
        product.setActive(false);
        Product saved = productRepository.save(product);
        eventPublisher.publishEvent(
                new ProductChangedEvent(saved.getId(), saved.getName(), saved.isActive())
        );
    }

    @Transactional
    public ProductResponseDto reactivate(UUID id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found."));
        if (!product.getCategory().isActive()){
            throw new CategoryInactiveException("Category is inactive.");
        }
        product.setActive(true);
        Product saved = productRepository.save(product);
        eventPublisher.publishEvent(
                new ProductChangedEvent(saved.getId(), saved.getName(), saved.isActive())
        );
        return productMapper.toResponse(saved);
    }





















}
