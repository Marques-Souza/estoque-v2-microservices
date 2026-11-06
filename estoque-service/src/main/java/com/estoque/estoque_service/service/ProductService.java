package com.estoque.estoque_service.service;

import com.estoque.estoque_service.event.ProductChangedEvent;
import com.estoque.estoque_service.model.Product;
import com.estoque.estoque_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public void syncProduct(ProductChangedEvent event) {
        Product product = productRepository.findById(event.productId())
                .orElseGet(Product::new);

        product.setProductId(event.productId());
        product.setName(event.name());
        product.setActive(event.active());

        productRepository.save(product);
    }
}