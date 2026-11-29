package com.franciszek.shop.adapter.out.persistence;

import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryIdempotencyRecordRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryProductRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryTransactionRunner;
import com.franciszek.shop.application.port.out.IdempotencyRecordRepository;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.application.port.out.ProductRepository;
import com.franciszek.shop.application.port.out.TransactionRunner;

class InMemoryPersistenceTest extends PersistenceContract {

    private final InMemoryOrderRepositoryAdapter orders = new InMemoryOrderRepositoryAdapter();
    private final InMemoryProductRepositoryAdapter products = new InMemoryProductRepositoryAdapter();
    private final InMemoryIdempotencyRecordRepositoryAdapter idempotencyRecords =
            new InMemoryIdempotencyRecordRepositoryAdapter();
    private final InMemoryTransactionRunner transactions = new InMemoryTransactionRunner();

    @Override
    protected OrderRepository orders() {
        return orders;
    }

    @Override
    protected ProductRepository products() {
        return products;
    }

    @Override
    protected IdempotencyRecordRepository idempotencyRecords() {
        return idempotencyRecords;
    }

    @Override
    protected TransactionRunner transactions() {
        return transactions;
    }
}
