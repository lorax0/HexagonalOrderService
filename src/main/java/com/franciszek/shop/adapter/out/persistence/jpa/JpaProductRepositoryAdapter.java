package com.franciszek.shop.adapter.out.persistence.jpa;

import com.franciszek.shop.application.port.out.ProductRepository;
import com.franciszek.shop.domain.model.Product;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Profile("!in-memory")
@Transactional(readOnly = true)
public class JpaProductRepositoryAdapter implements ProductRepository {

    private static final Sort BY_NAME = Sort.by("name", "id");

    private final SpringDataProductRepository repository;

    public JpaProductRepositoryAdapter(SpringDataProductRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Product save(Product product) {
        return repository.save(ProductJpaEntity.fromDomain(product)).toDomain();
    }

    @Override
    @Transactional
    public void saveAll(Collection<Product> products) {
        repository.saveAll(products.stream().map(ProductJpaEntity::fromDomain).toList());
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return repository.findById(id).map(ProductJpaEntity::toDomain);
    }

    @Override
    public List<Product> findAllById(Collection<UUID> ids) {
        return repository.findAllById(ids).stream()
                .map(ProductJpaEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public List<Product> findAllByIdForUpdate(Collection<UUID> ids) {
        return repository.findAllByIdForUpdate(ids).stream()
                .map(ProductJpaEntity::toDomain)
                .toList();
    }

    @Override
    public List<Product> findAll() {
        return repository.findAll(BY_NAME).stream()
                .map(ProductJpaEntity::toDomain)
                .toList();
    }
}
