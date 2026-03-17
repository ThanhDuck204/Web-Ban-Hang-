package com.example.controller.controller;

import com.example.controller.dto.ProductFilter;
import com.example.controller.model.Product;
import com.example.controller.service.CategoryService;
import com.example.controller.service.ImageService;
import com.example.controller.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    private static final String UPLOAD_DIR = "uploads/";

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ImageService imageService;

    /**
     * Display all products with optional filter parameters
     * Validates: Requirements 1.1, 1.6, 1.7, 2.1
     * 
     * @param category Filter by category name
     * @param promo Filter by promotion type (flash-sale, discount, online-only)
     * @param minPrice Filter by minimum price
     * @param maxPrice Filter by maximum price
     * @param sortBy Sort order (price-asc, price-desc, newest, best-selling)
     * @param model Spring MVC model
     * @return View name for product list page
     */
    @GetMapping
    public String showProductList(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String promo,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) String sortBy,
            Model model) {
        
        List<Product> products;
        
        // If any filter is applied, use filterProducts
        if (category != null || promo != null || minPrice != null || maxPrice != null || sortBy != null) {
            ProductFilter filter = new ProductFilter();
            filter.setCategory(category);
            filter.setPromo(promo);
            filter.setMinPrice(minPrice);
            filter.setMaxPrice(maxPrice);
            filter.setSortBy(sortBy);
            
            products = productService.filterProducts(filter);
        } else {
            products = productService.getAllProducts();
        }
        
        // Add attributes to model for view rendering
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("availableCategories", imageService.getAvailableCategories());
        
        // Add current filter values to maintain state in view
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedPromo", promo);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sortBy", sortBy);
        
        return "products/products-list";
    }

    /**
     * Display product detail page
     * Validates: Requirements 1.6, 2.1
     * 
     * @param id Product ID
     * @param model Spring MVC model
     * @return View name for product detail page
     */
    @GetMapping("/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        
        // Get related products from same category
        List<Product> relatedProducts = productService.getRelatedProducts(id, 4);
        
        // Add attributes to model for view rendering
        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", relatedProducts);
        model.addAttribute("imageService", imageService);
        
        return "products/product-detail";
    }

    // Show add product form
    @GetMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "products/add-product";
    }

    // Handle add product (CÓ IMAGE)
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String addProduct(@Valid Product product,
                             BindingResult result,
                             @RequestParam("imageFile") MultipartFile imageFile,
                             Model model) throws IOException {

        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "products/add-product";
        }

        if (!imageFile.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            Path uploadPath = Paths.get(UPLOAD_DIR);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Files.copy(imageFile.getInputStream(), uploadPath.resolve(fileName));
            product.setImage(fileName);
        }

        productService.addProduct(product);
        return "redirect:/products";
    }

    // Show edit product form
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);

        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "products/update-product";
    }

    // Handle update product (CÓ IMAGE)
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String updateProduct(@PathVariable Long id,
                                @Valid Product product,
                                BindingResult result,
                                @RequestParam("imageFile") MultipartFile imageFile,
                                Model model) throws IOException {

        if (result.hasErrors()) {
            product.setId(id);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "products/update-product";
        }

        if (!imageFile.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            Path uploadPath = Paths.get(UPLOAD_DIR);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Files.copy(imageFile.getInputStream(), uploadPath.resolve(fileName));
            product.setImage(fileName);
        }

        productService.updateProduct(product);
        return "redirect:/products";
    }

    // Delete product
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProductById(id);
        return "redirect:/products";
    }
}
