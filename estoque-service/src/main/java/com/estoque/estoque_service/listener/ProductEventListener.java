package com.estoque.estoque_service.listener;

import com.estoque.estoque_service.event.ProductChangedEvent;
import com.estoque.estoque_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductEventListener {

    private final ProductService productService;

    @KafkaListener(topics = "products")
    public void listen(ProductChangedEvent event){
        productService.syncProduct(event);
    }
}
