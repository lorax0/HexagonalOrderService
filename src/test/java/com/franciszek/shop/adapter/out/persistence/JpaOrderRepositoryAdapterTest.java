package com.franciszek.shop.adapter.out.persistence;

import com.franciszek.shop.adapter.out.persistence.jpa.JpaOrderRepositoryAdapter;
import com.franciszek.shop.adapter.out.persistence.jpa.SpringDataOrderRepository;
import com.franciszek.shop.application.port.out.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("h2")
@Import(JpaOrderRepositoryAdapter.class)
class JpaOrderRepositoryAdapterTest extends OrderRepositoryContract {

    @Autowired
    JpaOrderRepositoryAdapter repository;

    @Autowired
    SpringDataOrderRepository springData;

    // The test methods are declared in the contract class, so the test transaction from
    // @DataJpaTest does not cover them (no rollback). Clean the database by hand instead.
    @BeforeEach
    void cleanDatabase() {
        springData.deleteAll();
    }

    @Override
    protected OrderRepository repository() {
        return repository;
    }
}
