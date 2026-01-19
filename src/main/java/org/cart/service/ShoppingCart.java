package org.cart.service;

import org.cart.client.PricingClient;
import org.cart.domain.CartItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {
    private final PricingClient pricingClient;
    public static BigDecimal taxRate = new BigDecimal("0.125");
    Map<String, CartItem> cartItems;

    public ShoppingCart(PricingClient pricingClient) {
        this.pricingClient = pricingClient;
        this.cartItems = new HashMap<>();
    }

    public void addToCart(String productName, int quantity) {
        if(productName == null || productName.isBlank())
            throw new IllegalArgumentException("Product name cannot be null or empty");

        if(quantity<=0)
            throw new IllegalArgumentException("Quantity has to be greater than zero");

        cartItems.compute(productName, (key, existingCartItem) -> {
            if(existingCartItem==null){
                return new CartItem(productName, quantity, pricingClient.getPrice(productName).setScale(2, RoundingMode.HALF_UP));
            }
            else{
                return new CartItem(productName, quantity + existingCartItem.quantity(), existingCartItem.price());
            }
        });
    }

    public List<CartItem> getCartItems() {
        return new ArrayList<>(this.cartItems.values());
    }

    public BigDecimal getSubTotal() {
        return getCartItems().stream().map(CartItem::getTotalPrice).reduce(BigDecimal::add).orElse(
                BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTaxPayable() {
        return getSubTotal().multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalPayable() {
        return getSubTotal().add(getSubTotal().multiply(taxRate)).setScale(2, RoundingMode.HALF_UP);
    }
}
