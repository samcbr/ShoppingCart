package org.cart.domain;

import java.math.BigDecimal;

public record ProductDTO(String title, BigDecimal price) {
    public ProductDTO{
        if(price==null || price.compareTo(BigDecimal.ZERO)<0){
            throw new IllegalArgumentException("Price cannot be null or negative");
        }
    }
}
