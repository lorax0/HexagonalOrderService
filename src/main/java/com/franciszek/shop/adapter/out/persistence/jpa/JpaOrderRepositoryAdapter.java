package com.franciszek.shop.adapter.out.persistence.jpa;

import com.franciszek.shop.application.port.Page;
import com.franciszek.shop.application.port.PageQuery;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.domain.model.Order;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@Profile("!in-memory")
@Transactional(readOnly = true)
public class JpaOrderRepositoryAdapter implements OrderRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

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
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<Order> findByIdForUpdate(UUID id) {
        return repository.findByIdForUpdate(id).map(OrderJpaEntity::toDomain);
    }

    @Override
    public Page<Order> findAll(PageQuery query) {
        var page = repository.findAll(PageRequest.of(query.page(), query.size(), NEWEST_FIRST));
        return new Page<>(
                page.getContent().stream().map(OrderJpaEntity::toDomain).toList(),
                query.page(),
                query.size(),
                page.getTotalElements());
    }
}
