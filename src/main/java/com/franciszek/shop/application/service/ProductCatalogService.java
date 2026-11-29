package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.CatalogManagement;
import com.franciszek.shop.application.port.in.ProductNotFoundException;
import com.franciszek.shop.application.port.in.ProductQueries;
import com.franciszek.shop.application.port.out.ProductRepository;
import com.franciszek.shop.application.port.out.TransactionRunner;
import com.franciszek.shop.domain.model.Product;

import java.util.List;
import java.util.UUID;

public class ProductCatalogService implements ProductQueries, CatalogManagement {

    private final ProductRepository productRepository;
    private final TransactionRunner transactionRunner;

    public ProductCatalogService(ProductRepository productRepository, TransactionRunner transactionRunner) {
        this.productRepository = productRepository;
        this.transactionRunner = transactionRunner;
    }

    @Override
    public Product getProduct(UUID id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    @Override
    public Product addProduct(NewProduct command) {
        return productRepository.save(Product.create(command.name(), command.unitPrice(), command.stock()));
    }

    @Override
    public Product restock(UUID productId, int quantity) {
        return transactionRunner.inTransaction(() -> {
            Product product = productRepository.findAllByIdForUpdate(List.of(productId)).stream()
                    .findFirst()
                    .orElseThrow(() -> new ProductNotFoundException(productId));
            return productRepository.save(product.restock(quantity));
        });
    }
}
