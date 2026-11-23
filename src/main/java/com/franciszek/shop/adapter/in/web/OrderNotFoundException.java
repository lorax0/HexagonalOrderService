package com.franciszek.shop.adapter.in.web;

import java.util.UUID;

class OrderNotFoundException extends RuntimeException {

    OrderNotFoundException(UUID id) {
        super("Order " + id + " was not found.");
    }
}
