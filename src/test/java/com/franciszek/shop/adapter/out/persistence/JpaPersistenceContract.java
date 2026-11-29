package com.franciszek.shop.adapter.out.persistence;

import com.franciszek.shop.adapter.out.persistence.jpa.JpaIdempotencyRecordRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.jpa.JpaOrderRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.jpa.JpaProductRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.jpa.JpaTransactionRunner;
import com.franciszek.shop.adapter.out.persistence.jpa.SpringDataIdempotencyRecordRepository;
import com.franciszek.shop.adapter.out.persistence.jpa.SpringDataOrderRepository;
import com.franciszek.shop.adapter.out.persistence.jpa.SpringDataProductRepository;
import com.franciszek.shop.application.port.out.IdempotencyRecordRepository;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.application.port.out.ProductRepository;
import com.franciszek.shop.application.port.out.TransactionRunner;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({
    JpaOrderRepositoryAdapter.class,
    JpaProductRepositoryAdapter.class,
    JpaIdempotencyRecordRepositoryAdapter.class,
    JpaTransactionRunner.class
})
abstract class JpaPersistenceContract extends PersistenceContract {

    @Autowired
    JpaOrderRepositoryAdapter orders;

    @Autowired
    JpaProductRepositoryAdapter products;

    @Autowired
    JpaIdempotencyRecordRepositoryAdapter idempotencyRecords;

    @Autowired
    JpaTransactionRunner transactions;

    @Autowired
    SpringDataIdempotencyRecordRepository springDataIdempotencyRecords;

    @Autowired
    SpringDataOrderRepository springDataOrders;

    @Autowired
    SpringDataProductRepository springDataProducts;

    @BeforeEach
    void cleanDatabase() {
        springDataIdempotencyRecords.deleteAll();
        springDataOrders.deleteAll();
        springDataProducts.deleteAll();
    }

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
