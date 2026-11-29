package com.franciszek.shop.adapter.out.persistence.inmemory;

import com.franciszek.shop.application.port.out.ProductRepository;
import com.franciszek.shop.domain.model.Product;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
@Profile("in-memory")
public class InMemoryProductRepositoryAdapter implements ProductRepository {

    private static final Comparator<Product> BY_NAME = Comparator.comparing(Product::name)
            .thenComparing(product -> product.id().toString());

    private final ConcurrentMap<UUID, Product> products = new ConcurrentHashMap<>();

    @Override
    public Product save(Product product) {
        products.put(product.id(), product);
        return product;
    }

    @Override
    public void saveAll(Collection<Product> products) {
        products.forEach(this::save);
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAllById(Collection<UUID> ids) {
        return ids.stream()
                .distinct()
                .map(products::get)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<Product> findAllByIdForUpdate(Collection<UUID> ids) {
        return findAllById(ids);
    }

    @Override
    public List<Product> findAll() {
        return products.values().stream().sorted(BY_NAME).toList();
    }
}
