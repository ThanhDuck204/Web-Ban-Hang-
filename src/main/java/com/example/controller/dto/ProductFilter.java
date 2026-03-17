package com.example.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductFilter {
    private String category;
    private Integer minPrice;
    private Integer maxPrice;
    private String promo; // flash-sale, discount, online-only
    private String sortBy; // price-asc, price-desc, newest, best-selling
    private Integer page;
    private Integer pageSize;

    public ProductFilter(String category, Integer minPrice, Integer maxPrice, String promo) {
        this.category = category;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.promo = promo;
        this.page = 0;
        this.pageSize = 20;
    }
}
