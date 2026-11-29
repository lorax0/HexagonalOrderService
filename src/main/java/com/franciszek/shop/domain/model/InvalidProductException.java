package com.franciszek.shop.domain.model;

public class InvalidProductException extends DomainValidationException {

    public InvalidProductException(String message) {
        super(message);
    }
}
