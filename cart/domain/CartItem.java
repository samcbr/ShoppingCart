package org.cart.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record CartItem(String productName, int quantity, BigDecimal price) {
    public BigDecimal getTotal() {
        return price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }
}
