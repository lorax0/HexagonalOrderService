package com.franciszek.shop.adapter.out.persistence.jpa;

import com.franciszek.shop.application.port.out.IdempotencyRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "idempotency_keys")
public class IdempotencyRecordJpaEntity implements Persistable<String> {

    @Id
    @Column(name = "idempotency_key", length = 100)
    private String key;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected IdempotencyRecordJpaEntity() {}

    static IdempotencyRecordJpaEntity fromDomain(IdempotencyRecord record) {
        IdempotencyRecordJpaEntity entity = new IdempotencyRecordJpaEntity();
        entity.key = record.key();
        entity.requestHash = record.requestHash();
        entity.orderId = record.orderId();
        entity.createdAt = record.createdAt();
        return entity;
    }

    IdempotencyRecord toDomain() {
        return new IdempotencyRecord(key, requestHash, orderId, createdAt);
    }

    @Override
    public String getId() {
        return key;
    }

    @Override
    public boolean isNew() {
        return true;
    }
}
