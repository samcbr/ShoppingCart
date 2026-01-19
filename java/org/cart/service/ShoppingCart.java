package org.cart.service;

import org.cart.client.PricingClient;
import org.cart.domain.CartItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {
    private final BigDecimal TAX_RATE = BigDecimal.valueOf(0.125);
    PricingClient pricingClient;
    Map<String, CartItem> cartItems;

    public ShoppingCart(PricingClient pricingClient){
        this.pricingClient = pricingClient;
        cartItems = new HashMap<>();
    }

    /**
     * Adds a product to the shopping cart.
     * <p>
     * If the product already exists in the cart, the quantity is increased.
     * Otherwise, the product price is fetched from the price service and a new item is added.
     *
     * @param productName the name of the product to add (e.g., "cornflakes")
     * @param quantity the quantity to add, must be greater than 0
     * @throws IllegalArgumentException if quantity is less than or equal to 0
     * @throws RuntimeException if the product price cannot be retrieved from the price service
     */
    public void addToCart(String productName, int quantity) {
        if(quantity<=0){
            throw new IllegalArgumentException("The quantity to add, must be greater than 0");
        }

        if(productName == null || productName.isBlank()){
            throw new IllegalArgumentException("Product name cannot be null");
        }

        cartItems.compute(productName, (key, existing) -> {
            if (existing == null) {
                BigDecimal price = pricingClient.getPrice(productName).setScale(2, RoundingMode.HALF_UP);
                return new CartItem(productName, quantity, price);
            } else {
                return new CartItem(
                        productName,
                        existing.quantity() + quantity,
                        existing.price()
                );
            }
        });
    }

    public BigDecimal getSubTotal() {
        return cartItems.values().stream().map(CartItem::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(
                2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTaxPayable() {
        return getSubTotal().multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalPayable() {
        return getSubTotal().add(getTaxPayable()).setScale(2, RoundingMode.HALF_UP);
    }

    public Map<String, CartItem> get() {
        return new HashMap<>(cartItems);
    }
}
