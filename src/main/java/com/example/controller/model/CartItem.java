package com.example.controller.model;

/**
 * Non-persistent model class representing a product and its quantity in the shopping cart.
 * This class is used only in HTTP Session and is not persisted to the database.
 */
public class CartItem {
    private Product product;
    private int quantity;

    /**
     * Default constructor
     */
    public CartItem() {
    }

    /**
     * Parameterized constructor
     * @param product the product in the cart
     * @param quantity the quantity of the product
     */
    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    /**
     * Gets the product
     * @return the product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Sets the product
     * @param product the product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Gets the quantity
     * @return the quantity
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Sets the quantity
     * @param quantity the quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * Calculates the subtotal (price × quantity) without discount
     * @return the subtotal amount
     */
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }

    /**
     * Calculates the discounted subtotal (discounted price × quantity)
     * If the product has a discount, applies it to the price before multiplying by quantity
     * @return the discounted subtotal amount
     */
    public double getDiscountedSubtotal() {
        double price = product.getPrice();
        Integer discount = product.getDiscount();
        if (discount != null && discount > 0) {
            price = price * (1 - discount / 100.0);
        }
        return price * quantity;
    }
}
