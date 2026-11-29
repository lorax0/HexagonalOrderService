package com.franciszek.shop.adapter.out.persistence.jpa;

import com.franciszek.shop.application.port.out.TransactionRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

@Component
@Profile("!in-memory")
public class JpaTransactionRunner implements TransactionRunner {

    private final TransactionTemplate transactionTemplate;

    public JpaTransactionRunner(PlatformTransactionManager transactionManager) {
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public <T> T inTransaction(Supplier<T> work) {
        return transactionTemplate.execute(status -> work.get());
    }
}
