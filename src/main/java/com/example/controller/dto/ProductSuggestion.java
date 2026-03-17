package com.example.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductSuggestion {
    private Long id;
    private String name;
    private String image;
    private Double price;
    private Integer discount;
    private String category;

    public Double getDiscountedPrice() {
        if (discount != null && discount > 0) {
            return price * (1 - discount / 100.0);
        }
        return price;
    }
}
