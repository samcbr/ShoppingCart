package org.cart.client;

import java.math.BigDecimal;

public interface PricingClient {
    BigDecimal getPrice(String productName);
}
