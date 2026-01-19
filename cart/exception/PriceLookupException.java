package org.cart.exception;

public class PriceLookupException extends RuntimeException {
    public PriceLookupException(String message){
        super(message);
    }

    public PriceLookupException(String message, Exception e) {
        super(message, e);
    }
}
