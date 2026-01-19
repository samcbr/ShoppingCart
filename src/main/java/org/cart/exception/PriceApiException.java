package org.cart.exception;

public class PriceApiException extends RuntimeException {
    public PriceApiException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public PriceApiException(String message) {
        super(message);
    }
}
