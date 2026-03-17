package com.example.controller.service;

import com.example.controller.model.CartItem;
import com.example.controller.model.Product;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;
import org.springframework.web.context.WebApplicationContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Session-scoped service for managing shopping cart operations.
 * Each user session has an isolated instance of this service.
 */
@Service
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class CartService {

    /** Phí giao hàng tiêu chuẩn (30.000đ) */
    private static final double SHIPPING_FEE = 30000.0;

    /** Điều kiện miễn phí: tổng giá trị tối thiểu (10 triệu) */
    private static final double FREE_SHIPPING_MIN_PRICE = 10_000_000.0;

    /** Điều kiện miễn phí: số lượng sản phẩm tối thiểu */
    private static final int FREE_SHIPPING_MIN_QUANTITY = 2;

    private List<CartItem> cartItems = new ArrayList<>();

    /**
     * Adds a product to the cart with the specified quantity.
     * If the product already exists in the cart, increments the quantity.
     *
     * @param product the product to add
     * @param quantity the quantity to add
     */
    public void addItem(Product product, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        Optional<CartItem> existingItem = findCartItemByProductId(product.getId());
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            cartItems.add(new CartItem(product, quantity));
        }
    }

    /**
     * Removes a specific item from the cart by product ID.
     */
    public void removeItem(Long productId) {
        cartItems.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    /**
     * Clears all items from the cart.
     */
    public void clearCart() {
        cartItems.clear();
    }

    /**
     * Gets all cart items.
     */
    public List<CartItem> getCartItems() {
        return cartItems;
    }

    /**
     * Calculates the total price of all items in the cart (after discount).
     */
    public double getTotalPrice() {
        return cartItems.stream()
                .mapToDouble(CartItem::getDiscountedSubtotal)
                .sum();
    }

    /**
     * Gets the total number of items in the cart.
     */
    public int getItemCount() {
        return cartItems.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Tính phí giao hàng.
     * Miễn phí nếu giỏ hàng có ít nhất 2 sản phẩm VÀ tổng giá trị >= 10 triệu.
     * Ngược lại phí là 30.000đ.
     *
     * @return 0.0 nếu miễn phí, 30000.0 nếu có phí
     */
    public double getShippingFee() {
        int totalQty = getItemCount();
        double totalPrice = getTotalPrice();

        if (totalQty >= FREE_SHIPPING_MIN_QUANTITY && totalPrice >= FREE_SHIPPING_MIN_PRICE) {
            return 0.0;
        }
        return SHIPPING_FEE;
    }

    /**
     * Kiểm tra xem có đủ điều kiện miễn phí giao hàng không.
     */
    public boolean isFreeShipping() {
        return getShippingFee() == 0.0;
    }

    private Optional<CartItem> findCartItemByProductId(Long productId) {
        return cartItems.stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();
    }
}
