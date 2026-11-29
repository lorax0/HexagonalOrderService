package com.franciszek.shop.application.port.in;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(UUID id) {
        super("Product " + id + " was not found.");
    }
}
