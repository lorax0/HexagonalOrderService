package com.franciszek.shop.adapter.out.persistence.inmemory;

import com.franciszek.shop.application.port.out.DuplicateIdempotencyKeyException;
import com.franciszek.shop.application.port.out.IdempotencyRecord;
import com.franciszek.shop.application.port.out.IdempotencyRecordRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
@Profile("in-memory")
public class InMemoryIdempotencyRecordRepositoryAdapter implements IdempotencyRecordRepository {

    private final ConcurrentMap<String, IdempotencyRecord> records = new ConcurrentHashMap<>();

    @Override
    public Optional<IdempotencyRecord> findByKey(String key) {
        return Optional.ofNullable(records.get(key));
    }

    @Override
    public void save(IdempotencyRecord record) {
        if (records.putIfAbsent(record.key(), record) != null) {
            throw new DuplicateIdempotencyKeyException(record.key());
        }
    }
}
