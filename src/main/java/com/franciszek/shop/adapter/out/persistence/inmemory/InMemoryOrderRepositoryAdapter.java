package com.franciszek.shop.adapter.out.persistence.inmemory;

import com.franciszek.shop.application.port.Page;
import com.franciszek.shop.application.port.PageQuery;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.domain.model.Order;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
@Profile("in-memory")
public class InMemoryOrderRepositoryAdapter implements OrderRepository {

    private static final Comparator<Order> NEWEST_FIRST = Comparator.comparing(Order::createdAt)
            .thenComparing(order -> order.id().toString())
            .reversed();

    private final ConcurrentMap<UUID, Order> orders = new ConcurrentHashMap<>();

    @Override
    public Order save(Order order) {
        orders.put(order.id(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public Optional<Order> findByIdForUpdate(UUID id) {
        return findById(id);
    }

    @Override
    public Page<Order> findAll(PageQuery query) {
        List<Order> all = orders.values().stream().sorted(NEWEST_FIRST).toList();
        List<Order> content =
                all.stream().skip(query.offset()).limit(query.size()).toList();
        return new Page<>(content, query.page(), query.size(), all.size());
    }
}
