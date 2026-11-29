package com.franciszek.shop.application.port.in;

import com.franciszek.shop.application.port.Page;
import com.franciszek.shop.application.port.PageQuery;
import com.franciszek.shop.domain.model.Order;

import java.util.UUID;

public interface OrderQueries {

    Order getOrder(UUID id);

    Page<Order> getOrders(PageQuery query);
}
