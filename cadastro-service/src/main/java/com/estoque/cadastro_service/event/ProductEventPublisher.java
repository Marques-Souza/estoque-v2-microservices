package com.estoque.cadastro_service.event;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductEventPublisher {

    private final KafkaTemplate<String , ProductChangedEvent> kafkaTemplate;

    public void publish(ProductChangedEvent event){
        kafkaTemplate.send("products", event.productId().toString(), event);
    }
}
