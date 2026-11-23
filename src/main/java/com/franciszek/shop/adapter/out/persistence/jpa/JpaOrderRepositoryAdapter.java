package com.franciszek.shop.adapter.out.persistence.jpa;

import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.domain.model.Order;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Profile("h2")
@Transactional(readOnly = true)
public class JpaOrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository repository;

    public JpaOrderRepositoryAdapter(SpringDataOrderRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Order save(Order order) {
        return repository.save(OrderJpaEntity.fromDomain(order)).toDomain();
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return repository.findById(id).map(OrderJpaEntity::toDomain);
    }

    @Override
    public List<Order> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt", "id"))
                .stream().map(OrderJpaEntity::toDomain).toList();
    }
}
