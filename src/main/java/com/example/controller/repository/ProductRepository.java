package com.example.controller.repository;

import com.example.controller.model.Category;
import com.example.controller.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Tìm sản phẩm theo category
    List<Product> findByCategory(Category category);
    
    // Tìm sản phẩm nổi bật
    List<Product> findByFeaturedTrue();
    
    // Tìm sản phẩm flash sale
    List<Product> findByFlashSaleTrue();
    
    // Tìm sản phẩm theo khoảng giá
    List<Product> findByPriceBetween(Double minPrice, Double maxPrice);
    
    // Tìm sản phẩm theo category và khoảng giá
    List<Product> findByCategoryAndPriceBetween(Category category, Double minPrice, Double maxPrice);
}
