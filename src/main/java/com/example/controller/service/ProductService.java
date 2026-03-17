package com.example.controller.service;

import com.example.controller.dto.ProductFilter;
import com.example.controller.model.Category;
import com.example.controller.model.Product;
import com.example.controller.repository.CategoryRepository;
import com.example.controller.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // Retrieve all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Retrieve product by id
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Product with ID " + id + " does not exist."));
    }

    // Get products by category
    public List<Product> getProductsByCategory(String categoryName) {
        Category category = categoryRepository.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(categoryName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Category " + categoryName + " does not exist."));
        return productRepository.findByCategory(category);
    }

    // Get flash sale products
    public List<Product> getFlashSaleProducts() {
        return productRepository.findByFlashSaleTrue();
    }

    // Get new products sorted by createdAt DESC
    public List<Product> getNewProducts(int limit) {
        List<Product> allProducts = productRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return allProducts.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Get best selling products sorted by soldCount DESC
    public List<Product> getBestSellingProducts(int limit) {
        List<Product> allProducts = productRepository.findAll(Sort.by(Sort.Direction.DESC, "soldCount"));
        return allProducts.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Get related products based on category
    public List<Product> getRelatedProducts(Long productId, int limit) {
        Product product = getProductById(productId);
        if (product.getCategory() == null) {
            return List.of();
        }

        List<Product> relatedProducts = productRepository.findByCategory(product.getCategory());
        return relatedProducts.stream()
                .filter(p -> !p.getId().equals(productId))
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Filter products with ProductFilter DTO
    public List<Product> filterProducts(ProductFilter filter) {
        List<Product> products = productRepository.findAll();

        // Filter by category
        if (filter.getCategory() != null && !filter.getCategory().isEmpty()) {
            products = products.stream()
                    .filter(p -> p.getCategory() != null &&
                            p.getCategory().getName().equalsIgnoreCase(filter.getCategory()))
                    .collect(Collectors.toList());
        }

        // Filter by price range
        if (filter.getMinPrice() != null) {
            products = products.stream()
                    .filter(p -> p.getPrice() >= filter.getMinPrice())
                    .collect(Collectors.toList());
        }
        if (filter.getMaxPrice() != null) {
            products = products.stream()
                    .filter(p -> p.getPrice() <= filter.getMaxPrice())
                    .collect(Collectors.toList());
        }

        // Filter by promo type
        if (filter.getPromo() != null && !filter.getPromo().isEmpty()) {
            switch (filter.getPromo().toLowerCase()) {
                case "flash-sale":
                    products = products.stream()
                            .filter(p -> p.getFlashSale() != null && p.getFlashSale())
                            .collect(Collectors.toList());
                    break;
                case "discount":
                    products = products.stream()
                            .filter(p -> p.getDiscount() != null && p.getDiscount() > 0)
                            .collect(Collectors.toList());
                    break;
                case "online-only":
                    // For now, treat online-only as featured products
                    products = products.stream()
                            .filter(p -> p.getFeatured() != null && p.getFeatured())
                            .collect(Collectors.toList());
                    break;
            }
        }

        // Sort products
        if (filter.getSortBy() != null && !filter.getSortBy().isEmpty()) {
            switch (filter.getSortBy().toLowerCase()) {
                case "price-asc":
                    products = products.stream()
                            .sorted((p1, p2) -> p1.getPrice().compareTo(p2.getPrice()))
                            .collect(Collectors.toList());
                    break;
                case "price-desc":
                    products = products.stream()
                            .sorted((p1, p2) -> p2.getPrice().compareTo(p1.getPrice()))
                            .collect(Collectors.toList());
                    break;
                case "newest":
                    products = products.stream()
                            .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                            .collect(Collectors.toList());
                    break;
                case "best-selling":
                    products = products.stream()
                            .sorted((p1, p2) -> {
                                int sold1 = p1.getSoldCount() != null ? p1.getSoldCount() : 0;
                                int sold2 = p2.getSoldCount() != null ? p2.getSoldCount() : 0;
                                return Integer.compare(sold2, sold1);
                            })
                            .collect(Collectors.toList());
                    break;
            }
        }

        return products;
    }

    // Save product (add or update)
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    // Delete product by id
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalStateException("Product with ID " + id + " does not exist.");
        }
        productRepository.deleteById(id);
    }

    // Add new product (có image) - kept for backward compatibility
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    // Update existing product (có image) - kept for backward compatibility
    public Product updateProduct(@NotNull Product product) {
        Product existingProduct = productRepository.findById(product.getId())
                .orElseThrow(() -> new IllegalStateException("Product with ID " +
                        product.getId() + " does not exist."));

        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setImage(product.getImage());

        // Update new fields
        if (product.getDiscount() != null) {
            existingProduct.setDiscount(product.getDiscount());
        }
        if (product.getStock() != null) {
            existingProduct.setStock(product.getStock());
        }
        if (product.getFeatured() != null) {
            existingProduct.setFeatured(product.getFeatured());
        }
        if (product.getFlashSale() != null) {
            existingProduct.setFlashSale(product.getFlashSale());
        }
        if (product.getSpecifications() != null) {
            existingProduct.setSpecifications(product.getSpecifications());
        }
        if (product.getPromoStock() != null) {
            existingProduct.setPromoStock(product.getPromoStock());
        }
        if (product.getPromoTotal() != null) {
            existingProduct.setPromoTotal(product.getPromoTotal());
        }

        return productRepository.save(existingProduct);
    }

    // Delete product by id - kept for backward compatibility
    public void deleteProductById(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalStateException("Product with ID " + id + " does not exist.");
        }
        productRepository.deleteById(id);
    }
}
