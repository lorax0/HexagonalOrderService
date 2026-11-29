package com.franciszek.shop.domain.model;

public abstract class DomainValidationException extends IllegalArgumentException {

    protected DomainValidationException(String message) {
        super(message);
    }
}
