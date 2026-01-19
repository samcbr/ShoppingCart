package org.cart.domain;

import java.math.BigDecimal;

public record CartItem(String productName, int quantity, BigDecimal price) {
    public BigDecimal getTotalPrice(){
        return BigDecimal.valueOf(quantity).multiply(price);
    }
}
