package com.franciszek.shop.adapter.out.persistence;

import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import com.franciszek.shop.application.port.out.OrderRepository;

class InMemoryOrderRepositoryAdapterTest extends OrderRepositoryContract {

    private final InMemoryOrderRepositoryAdapter repository = new InMemoryOrderRepositoryAdapter();

    @Override
    protected OrderRepository repository() {
        return repository;
    }
}
