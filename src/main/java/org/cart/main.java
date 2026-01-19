package org.cart;

import org.cart.client.EqualExpertsPricingClient;
import org.cart.client.PricingClient;
import org.cart.domain.CartItem;
import org.cart.service.ShoppingCart;

import java.math.BigDecimal;
import java.util.List;

public class main {
    public static void main(String[] args) {
        // Setup
        String baseUrl = "https://equalexperts.github.io/";
        PricingClient pricingClient = new EqualExpertsPricingClient(baseUrl);
        ShoppingCart cart = new ShoppingCart(pricingClient);

        // Add products to cart
        cart.addToCart("cornflakes", 1);
        cart.addToCart("cornflakes", 1);  // Quantity aggregates to 2
        cart.addToCart("weetabix", 1);

        // Get cart state
        List<CartItem> items = cart.getCartItems();
        BigDecimal subtotal = cart.getSubTotal();      // 15.02
        BigDecimal tax = cart.getTaxPayable();         // 1.88
        BigDecimal total = cart.getTotalPayable();     // 16.90

        System.out.println("subtotal " + subtotal);
        System.out.println("tax " + tax);
        System.out.println("total " + total);
    }
}
