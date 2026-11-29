package com.franciszek.shop.application.port.out;

import java.util.Optional;

public interface IdempotencyRecordRepository {

    Optional<IdempotencyRecord> findByKey(String key);

    void save(IdempotencyRecord record);
}
