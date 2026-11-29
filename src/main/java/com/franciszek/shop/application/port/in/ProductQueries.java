package com.franciszek.shop.application.port.in;

import com.franciszek.shop.domain.model.Product;

import java.util.List;
import java.util.UUID;

public interface ProductQueries {

    Product getProduct(UUID id);

    List<Product> getProducts();
}
