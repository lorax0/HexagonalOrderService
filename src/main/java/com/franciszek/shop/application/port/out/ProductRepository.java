package com.franciszek.shop.application.port.out;

import com.franciszek.shop.domain.model.Product;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

    Product save(Product product);

    void saveAll(Collection<Product> products);

    Optional<Product> findById(UUID id);

    List<Product> findAllById(Collection<UUID> ids);

    List<Product> findAllByIdForUpdate(Collection<UUID> ids);

    List<Product> findAll();
}
