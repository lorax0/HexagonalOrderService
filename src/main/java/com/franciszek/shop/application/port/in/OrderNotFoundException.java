package com.franciszek.shop.application.port.in;

import java.util.UUID;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(UUID id) {
        super("Order " + id + " was not found.");
    }
}
