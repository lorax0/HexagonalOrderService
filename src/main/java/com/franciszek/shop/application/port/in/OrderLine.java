package com.franciszek.shop.application.port.in;

import java.util.UUID;

public record OrderLine(UUID productId, int quantity) {}
