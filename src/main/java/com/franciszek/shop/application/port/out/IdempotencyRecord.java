package com.franciszek.shop.application.port.out;

import java.time.Instant;
import java.util.UUID;

public record IdempotencyRecord(String key, String requestHash, UUID orderId, Instant createdAt) {}
