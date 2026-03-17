package com.example.controller.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@RequiredArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_product_category", columnList = "category_id"),
    @Index(name = "idx_product_price", columnList = "price"),
    @Index(name = "idx_product_discount", columnList = "discount"),
    @Index(name = "idx_product_featured", columnList = "featured"),
    @Index(name = "idx_product_flash_sale", columnList = "flash_sale")
})
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private Double price;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column
    private Integer discount; // Phần trăm giảm giá (0-100)

    @Column
    private String image; // Hình ảnh chính

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductImage> images = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @Column
    private Integer stock;

    @Column
    private Boolean featured; // Sản phẩm nổi bật cho trang chủ

    @Column(name = "flash_sale")
    private Boolean flashSale; // Sản phẩm flash sale

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "view_count")
    private Integer viewCount;

    @Column(name = "sold_count")
    private Integer soldCount;

    @Column(name = "promo_stock")
    private Integer promoStock; // Số lượng sản phẩm khuyến mãi còn lại (VD: 3)

    @Column(name = "promo_total")
    private Integer promoTotal; // Tổng số lượng sản phẩm khuyến mãi (VD: 15)

    @Column(columnDefinition = "TEXT")
    private String specifications; // JSON string chứa thông số kỹ thuật

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (viewCount == null) viewCount = 0;
        if (soldCount == null) soldCount = 0;
        if (featured == null) featured = false;
        if (flashSale == null) flashSale = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}