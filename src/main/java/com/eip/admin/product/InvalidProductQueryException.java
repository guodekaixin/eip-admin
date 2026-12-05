package com.eip.admin.product;

public class InvalidProductQueryException extends RuntimeException {

    public InvalidProductQueryException(String message) {
        super(message);
    }
}