package com.franciszek.shop.domain.model;

public class InvalidOrderException extends DomainValidationException {

    public InvalidOrderException(String message) {
        super(message);
    }
}
