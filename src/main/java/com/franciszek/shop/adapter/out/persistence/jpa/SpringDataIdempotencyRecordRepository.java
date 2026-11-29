package com.franciszek.shop.adapter.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataIdempotencyRecordRepository extends JpaRepository<IdempotencyRecordJpaEntity, String> {}
