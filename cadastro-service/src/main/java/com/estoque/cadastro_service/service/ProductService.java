package com.estoque.cadastro_service.service;

import com.estoque.cadastro_service.mapper.ProductMapper;
import com.estoque.cadastro_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

}
