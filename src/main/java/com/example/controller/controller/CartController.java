package com.example.controller.controller;

import com.example.controller.model.Product;
import com.example.controller.model.CartItem;
import com.example.controller.service.CartService;
import com.example.controller.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller cho giỏ hàng. Quản lý xem, thêm, xóa, cập nhật số lượng sản phẩm.
 */
@Controller
@RequestMapping("/cart")
@PreAuthorize("hasRole('USER')")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    /**
     * Hiển thị giỏ hàng với phí giao hàng.
     */
    @GetMapping
    public String viewCart(Model model) {
        double totalPrice = cartService.getTotalPrice();
        double shippingFee = cartService.getShippingFee();
        boolean freeShipping = cartService.isFreeShipping();
        int earnedPoints = (int) (totalPrice / 10000);

        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("shippingFee", shippingFee);
        model.addAttribute("freeShipping", freeShipping);
        model.addAttribute("totalWithShipping", totalPrice + shippingFee);
        model.addAttribute("earnedPoints", earnedPoints);
        model.addAttribute("itemCount", cartService.getItemCount());
        return "cart/cart";
    }

    /**
     * Thêm sản phẩm vào giỏ hàng.
     * Validate: số lượng không được vượt quá promoStock của sản phẩm.
     */
    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId, @RequestParam int quantity,
            RedirectAttributes redirectAttributes) {
        Product product = productService.getProductById(productId);

        // Validate số lượng khuyến mãi
        if (product.getPromoStock() != null && product.getPromoStock() > 0) {
            if (quantity > product.getPromoStock()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Số lượng vượt quá số suất khuyến mãi còn lại (" + product.getPromoStock() + " suất)!");
                return "redirect:/products";
            }
        }

        cartService.addItem(product, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm vào giỏ hàng!");
        return "redirect:/cart";
    }

    /**
     * Cập nhật số lượng sản phẩm trong giỏ hàng.
     * Validate: số lượng mới không vượt quá promoStock.
     */
    @PostMapping("/update")
    public String updateQuantity(@RequestParam Long productId, @RequestParam int quantity,
            RedirectAttributes redirectAttributes) {
        if (quantity < 1) {
            cartService.removeItem(productId);
            return "redirect:/cart";
        }

        Product product = productService.getProductById(productId);
        if (product.getPromoStock() != null && product.getPromoStock() > 0 && quantity > product.getPromoStock()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Số lượng vượt quá số suất khuyến mãi còn lại (" + product.getPromoStock() + " suất)!");
            return "redirect:/cart";
        }

        // Cập nhật: xóa cũ, thêm mới với số lượng mới
        cartService.removeItem(productId);
        cartService.addItem(product, quantity);
        return "redirect:/cart";
    }

    /**
     * Xóa sản phẩm khỏi giỏ hàng.
     */
    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long productId) {
        cartService.removeItem(productId);
        return "redirect:/cart";
    }

    /**
     * Xóa toàn bộ giỏ hàng.
     */
    @PostMapping("/clear")
    public String clearCart() {
        cartService.clearCart();
        return "redirect:/cart";
    }
}
