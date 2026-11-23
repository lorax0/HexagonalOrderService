package com.franciszek.shop.domain.model;

/**
 * Thrown when an order breaks a domain rule, e.g. a non-positive price or an empty item list.
 */
public class InvalidOrderException extends IllegalArgumentException {

    public InvalidOrderException(String message) {
        super(message);
    }
}
