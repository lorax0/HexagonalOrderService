package com.franciszek.shop.adapter.out.persistence.jpa;

import com.franciszek.shop.application.port.out.DuplicateIdempotencyKeyException;
import com.franciszek.shop.application.port.out.IdempotencyRecord;
import com.franciszek.shop.application.port.out.IdempotencyRecordRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Profile("!in-memory")
@Transactional(readOnly = true)
public class JpaIdempotencyRecordRepositoryAdapter implements IdempotencyRecordRepository {

    private final SpringDataIdempotencyRecordRepository repository;

    public JpaIdempotencyRecordRepositoryAdapter(SpringDataIdempotencyRecordRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<IdempotencyRecord> findByKey(String key) {
        return repository.findById(key).map(IdempotencyRecordJpaEntity::toDomain);
    }

    @Override
    @Transactional
    public void save(IdempotencyRecord record) {
        try {
            repository.saveAndFlush(IdempotencyRecordJpaEntity.fromDomain(record));
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateIdempotencyKeyException(record.key());
        }
    }
}
