package com.franciszek.shop.application.port.out;

public class DuplicateIdempotencyKeyException extends RuntimeException {

    public DuplicateIdempotencyKeyException(String key) {
        super("Idempotency key " + key + " is already used.");
    }
}
