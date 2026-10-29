package com.estoque.cadastro_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "products")
@Getter
@Setter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "code", nullable = false, length = 50, unique = true)
    private String code;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "unit_price", nullable = false,precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @Column(name = "image_public_id", nullable = false, length = 255)
    private String imagePublicId;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
}
